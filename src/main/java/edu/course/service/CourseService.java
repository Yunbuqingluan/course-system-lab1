package edu.course.service;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.model.StudentAccount;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** 纯业务逻辑层：不引用 Servlet / HTTP / Session，不维护数据，不返回状态码。 */
public class CourseService {

    private final CourseDao dao;

    public CourseService(CourseDao dao) {
        this.dao = Objects.requireNonNull(dao, "dao 不能为 null");
    }

    /** 登录成功返回 Student（绝不含密码），失败返回 null；不转换大小写、不去空格。 */
    public Student login(String studentId, String password) {
        if (studentId == null || studentId.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        StudentAccount account = dao.findStudentById(studentId);
        if (account == null || !account.password().equals(password)) {
            return null;
        }
        return new Student(account.studentId(), account.studentName());
    }

    /** DAO 取回全部课程后，只保留 remaining > 0 的课程，保持原有升序。 */
    public List<Course> getAvailableCourses() {
        List<Course> available = new ArrayList<>();
        for (Course course : dao.findAllCourses()) {
            if (course.remaining() > 0) {
                available.add(course);
            }
        }
        return Collections.unmodifiableList(available);
    }
}
