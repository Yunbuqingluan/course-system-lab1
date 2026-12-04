package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** 登录接口：只做参数校验、会话管理与响应，业务判断交给 Service。 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final int SESSION_SECONDS = 1800;

    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 必须在读取表单参数之前设置
        request.setCharacterEncoding("UTF-8");

        String contentType = request.getContentType();
        boolean formType = contentType != null
                && contentType.toLowerCase(java.util.Locale.ROOT)
                        .startsWith("application/x-www-form-urlencoded");
        String query = request.getQueryString();
        if (!formType || (query != null && !query.isBlank())) {
            invalidateExisting(request);
            JsonResponses.sendError(response, 400, "INVALID_PARAMETER", "学号和密码参数无效");
            return;
        }

        String[] ids = request.getParameterValues("studentId");
        String[] passwords = request.getParameterValues("password");
        if (ids == null || ids.length != 1 || passwords == null || passwords.length != 1
                || ids[0] == null || ids[0].isBlank()
                || passwords[0] == null || passwords[0].isBlank()) {
            invalidateExisting(request);
            JsonResponses.sendError(response, 400, "INVALID_PARAMETER", "学号和密码参数无效");
            return;
        }

        Student student;
        try {
            student = service.login(ids[0], passwords[0]);
        } catch (RuntimeException e) {
            // 基础设施异常：不暴露堆栈、密码、连接串；同时使已有会话失效
            LOG.log(Level.SEVERE, "登录处理内部异常：" + e.getMessage());
            invalidateExisting(request);
            JsonResponses.sendError(response, 500, "INTERNAL_ERROR", "服务器内部错误");
            return;
        }

        if (student == null) {
            invalidateExisting(request);
            JsonResponses.sendError(response, 401, "INVALID_CREDENTIALS", "学号或密码错误");
            return;
        }

        invalidateExisting(request);
        HttpSession session = request.getSession(true);
        session.setAttribute("studentId", student.studentId());
        session.setMaxInactiveInterval(SESSION_SECONDS);
        JsonResponses.sendStudent(response, student);
    }

    /** 只使已存在的会话失效，不为了检查身份主动创建新会话。 */
    private static void invalidateExisting(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
