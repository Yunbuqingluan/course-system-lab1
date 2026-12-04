package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 自编 DAO：只负责访问外部数据库，不含登录校验和可选课程筛选规则。
 * 连接配置统一从 Tomcat 进程环境变量读取；构造阶段不访问数据库。
 */
public class CourseDao {

    private static final Logger LOG = Logger.getLogger(CourseDao.class.getName());

    static {
        // Tomcat Web 应用类加载器下 SPI 自动注册可能不生效，显式注册所选数据库驱动
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOG.log(Level.WARNING, "MySQL JDBC 驱动类未找到");
        }
    }

    public CourseDao() {
        // 构造时不建表、不清库、不重建数据库，也不提前建立连接
    }

    /**
     * 按完整学号精确查询账号，区分大小写，不验证密码。
     * 查不到返回 null；只在数据库基础设施异常时抛出非受检异常。
     */
    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return null;
        }
        // CAST 为 BINARY 强制逐字节比较：即使库排序规则不区分大小写、忽略尾空格，也能精确匹配
        String sql = "SELECT student_id, student_name, password FROM students "
                + "WHERE CAST(student_id AS BINARY) = CAST(? AS BINARY)";
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new StudentAccount(rs.getString(1), rs.getString(2), rs.getString(3));
                }
                return null;
            }
        } catch (SQLException e) {
            logSqlFailure("查询学生账号失败", e);
            throw new IllegalStateException("数据库查询失败");
        }
    }

    /**
     * 返回全部课程（含 remaining = 0 的课程），按 course_id 升序；空表返回空 List。
     */
    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining "
                + "FROM courses ORDER BY course_id ASC";
        List<Course> courses = new ArrayList<>();
        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(new Course(rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getInt(4), rs.getInt(5), rs.getInt(6)));
            }
        } catch (SQLException e) {
            logSqlFailure("查询课程失败", e);
            throw new IllegalStateException("数据库查询失败");
        }
        return Collections.unmodifiableList(courses);
    }

    /** 每次查询新建连接，不在请求之间共享 Connection / Statement / ResultSet。 */
    private Connection openConnection() throws SQLException {
        String url = System.getenv("COURSE_DB_URL");
        if (url == null || url.isBlank()) {
            throw new SQLException("缺少数据库连接配置");
        }
        String user = System.getenv("COURSE_DB_USER");
        String password = System.getenv("COURSE_DB_PASSWORD");
        if (user != null && !user.isBlank()) {
            return DriverManager.getConnection(url, user, password == null ? "" : password);
        }
        return DriverManager.getConnection(url);
    }

    /** 只记录必要的 SQLState / 错误码与脱敏后的消息，不记录密码、含凭证的连接串或会话 ID。 */
    private static void logSqlFailure(String action, SQLException e) {
        LOG.log(Level.SEVERE, action + "，SQLState=" + e.getSQLState()
                + "，ErrorCode=" + e.getErrorCode() + "，Message=" + sanitize(e.getMessage()));
    }

    /** 脱敏：抹掉 JDBC URL 查询串里可能出现的凭证（指南 9.4）。 */
    private static String sanitize(String message) {
        if (message == null) {
            return "";
        }
        String safe = message.replaceAll("(?i)(password|pwd|user|username|token)=[^&\\s;]*", "$1=***");
        return safe.replaceAll("(?i)(jdbc:[a-z0-9]+://[^?\\s]*)\\?[^\\s]*", "$1?<redacted>");
    }
}
