package edu.course.controller;

import edu.course.model.Course;
import edu.course.model.Student;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 控制器层内部的固定结构 JSON 序列化工具。
 * 只使用标准 Java，不引入任何 JSON 库，也不使用 record.toString() 冒充 JSON。
 */
final class JsonResponses {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private JsonResponses() {
    }

    static void sendError(HttpServletResponse resp, int status, String code, String message)
            throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{\"code\":");
        appendString(json, code);
        json.append(",\"message\":");
        appendString(json, message);
        json.append(",\"data\":null}");
        send(resp, status, json.toString());
    }

    static void sendStudent(HttpServletResponse resp, Student student) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{\"code\":\"SUCCESS\",\"message\":");
        appendString(json, "登录成功");
        json.append(",\"data\":{\"studentId\":");
        appendString(json, student.studentId());
        json.append(",\"studentName\":");
        appendString(json, student.studentName());
        json.append("}}");
        send(resp, 200, json.toString());
    }

    static void sendCourses(HttpServletResponse resp, List<Course> courses) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{\"code\":\"SUCCESS\",\"message\":");
        appendString(json, "查询成功");
        json.append(",\"data\":[");
        for (int i = 0; i < courses.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            Course c = courses.get(i);
            json.append("{\"courseId\":");
            appendString(json, c.courseId());
            json.append(",\"courseName\":");
            appendString(json, c.courseName());
            json.append(",\"teacherName\":");
            appendString(json, c.teacherName());
            json.append(",\"credits\":").append(c.credits());
            json.append(",\"capacity\":").append(c.capacity());
            json.append(",\"remaining\":").append(c.remaining());
            json.append('}');
        }
        json.append("]}");
        send(resp, 200, json.toString());
    }

    private static void send(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(json);
    }

    /** 合法 JSON 字符串转义：引号、反斜杠、控制字符。 */
    private static void appendString(StringBuilder sb, String value) {
        sb.append('"');
        if (value != null) {
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                switch (c) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\b' -> sb.append("\\b");
                    case '\f' -> sb.append("\\f");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (c < 0x20) {
                            sb.append("\\u00").append(HEX[(c >> 4) & 0xF]).append(HEX[c & 0xF]);
                        } else {
                            sb.append(c);
                        }
                    }
                }
            }
        }
        sb.append('"');
    }
}
