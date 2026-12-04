package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.service.CourseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** 课程接口：只检查会话并调用 Service，不接收学号参数代替认证。 */
@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(CourseServlet.class.getName());

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object attribute = session == null ? null : session.getAttribute("studentId");
        if (!(attribute instanceof String studentId) || studentId.isBlank()) {
            JsonResponses.sendError(response, 401, "UNAUTHORIZED", "请先登录");
            return;
        }

        try {
            List<Course> courses = service.getAvailableCourses();
            JsonResponses.sendCourses(response, courses);
        } catch (RuntimeException e) {
            // 数据库连接/查询失败按 500 处理，不伪装成未登录或空课程表
            LOG.log(Level.SEVERE, "课程查询内部异常：" + e.getMessage());
            JsonResponses.sendError(response, 500, "INTERNAL_ERROR", "服务器内部错误");
        }
    }
}
