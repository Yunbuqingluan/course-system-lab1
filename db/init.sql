-- 高校选课系统实验数据库初始化脚本（可重复执行）
-- 只影响本实验的 course_system 库及其中两张表，不删除其他数据。
-- 执行顺序：先本脚本，再启动 Tomcat。重复执行只会按主键覆盖实验数据行。

CREATE DATABASE IF NOT EXISTS course_system
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE course_system;

CREATE TABLE IF NOT EXISTS students (
  student_id   VARCHAR(32) NOT NULL PRIMARY KEY,
  student_name VARCHAR(64) NOT NULL,
  password     VARCHAR(128) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS courses (
  course_id    VARCHAR(32) NOT NULL PRIMARY KEY,
  course_name  VARCHAR(128) NOT NULL,
  teacher_name VARCHAR(64) NOT NULL,
  credits      INT NOT NULL,
  capacity     INT NOT NULL,
  remaining    INT NOT NULL,
  CONSTRAINT chk_course_remaining CHECK (remaining >= 0 AND remaining <= capacity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 统一实验数据（虚构账号，仅用于教学）
INSERT INTO students (student_id, student_name, password) VALUES
  ('20260001', '张三', 'demo123'),
  ('20260002', '李四', 'demo456')
ON DUPLICATE KEY UPDATE student_name = VALUES(student_name), password = VALUES(password);

INSERT INTO courses (course_id, course_name, teacher_name, credits, capacity, remaining) VALUES
  ('CS001', 'Web应用开发', '王老师', 3, 40, 15),
  ('CS002', '计算机网络', '李老师', 4, 50, 8),
  ('CS003', '数据库原理', '张老师', 3, 40, 0),
  ('CS004', '操作系统', '刘老师', 4, 60, 20)
ON DUPLICATE KEY UPDATE course_name = VALUES(course_name), teacher_name = VALUES(teacher_name),
  credits = VALUES(credits), capacity = VALUES(capacity), remaining = VALUES(remaining);

-- 校验：应看到 2 名学生、4 门课程
SELECT COUNT(*) AS student_count FROM students;
SELECT COUNT(*) AS course_count FROM courses;
