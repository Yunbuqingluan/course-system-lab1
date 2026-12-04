# 实验一：高校选课系统（正式版）

原生 HTML/CSS/JavaScript + Java Servlet + 自编 DAO + 外部 MySQL。功能只有两个：学生登录、浏览可选课程（`remaining > 0`）。未引入任何第三方框架或通用运行库，唯一额外依赖是 MySQL JDBC 驱动。

## 环境
- JDK 17（`maven.compiler.release=17`）
- Apache Tomcat 10.1.62（Jakarta Servlet 6.0）
- Maven 3.9.x
- MySQL Server 9.6.0（独立运行）+ `com.mysql:mysql-connector-j:9.4.0`

## 目录与四层职责
```
pom.xml, README.md, db/, screenshots/
src/main/java/edu/course/
  model/      Student / StudentAccount / Course（教师给定公共契约，三个 record 原样）
  dao/        CourseDao（只访问数据库，PreparedStatement 参数化，不实现业务规则）
  service/    CourseService（登录校验、remaining>0 过滤，不碰 Servlet/Session）
  controller/ LoginServlet / CourseServlet（参数校验、会话、手写 JSON 响应）
src/main/webapp/
  index.html, courses.html, css/, js/
```
View 只走 HTTP；Controller 只调 Service 不越层查 DAO；Service 不碰 HTTP/Session；DAO 的数据库代码不外泄到上层。Servlet 用 `@WebServlet` 注解，不使用 web.xml，不使用 JSP。

## 构建与部署
```bash
mvn clean package                 # 生成 target/course-system.war
copy target\course-system.war %CATALINA_HOME%\webapps\
%CATALINA_HOME%\bin\startup.bat
```
访问 `http://localhost:8080/course-system/index.html`。

Tomcat 启动进程必须能读到三个环境变量（写在 `%CATALINA_HOME%\bin\setenv.bat` 或系统环境变量）：
```
COURSE_DB_URL=jdbc:mysql://localhost:3306/course_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
COURSE_DB_USER=course_app
COURSE_DB_PASSWORD=<your-db-password>     # 占位符，真实值不要提交
```
数据库初始化见 `db/README.md`。修改环境变量后需重启 Tomcat 进程。

## 测试账号与 API
| 账号 | 密码 |
|---|---|
| 20260001 | demo123 |
| 20260002 | demo456 |

- `POST ./api/login`（`application/x-www-form-urlencoded; charset=UTF-8`）：200 SUCCESS / 401 INVALID_CREDENTIALS / 400 INVALID_PARAMETER。
- `GET ./api/courses`（浏览器自动带 JSESSIONID）：200 SUCCESS（data 为 3 门课）/ 401 UNAUTHORIZED / 500 INTERNAL_ERROR。
- 所有响应均为 `application/json; charset=UTF-8`，`Cache-Control: no-store`，顶层 `code/message/data`。

## 测试要点
1. 登录成功 → 会话建立；刷新课程页保持登录，无需重复登录。
2. 错误密码、不存在学号 → 401，且旧会话失效。
3. 未登录直接访问 `courses.html` → 跳回登录页并显示“会话已失效或尚未登录，请重新登录”，接口返回 401。
   - 课程页右上角显示“欢迎，张三 / 李四”：登录成功后把 `studentName` 临时存入 `sessionStorage`（只存非敏感显示名，不存密码或 JSESSIONID），刷新保持，会话失效时清除。课程数据仍为统一数据，两账号课程相同。
4. 缺参/空参/重复参数/URL 带查询串/错误 Content-Type → 400。
5. 将 CS003 的 `remaining` 改为 1 → 课程接口立即出现 CS003；改回 0 → 消失（验证真实查库）。
6. 全部课程 `remaining` 设为 0 → 接口返回空列表，前端显示“暂无可选课程”空状态。
7. 停止 MySQL → 课程接口返回 500 INTERNAL_ERROR；恢复后正常。
8. 用浏览器 DevTools 的 Network / Application 面板核对状态码、响应 JSON 与 JSESSIONID Cookie；不得上传真实密码或会话 ID。

## 已完成的验证（2026-12-04，正式版复核）
| 项 | 结果 |
|---|---|
| JDK 17 + Maven 3.9.9 `mvn clean package` | 通过，生成 `target/course-system.war`（4.1 MB） |
| Tomcat 10.1.62 部署 `/course-system` | 通过，先清旧部署再放新 WAR |
| T01/T02 两个账号登录 | 通过，分别返回张三/李四 |
| T03/T04 错误密码、不存在学号 | 通过，统一 401 INVALID_CREDENTIALS |
| T05 缺参/空参/重复参数/错误 Content-Type/URL 查询串 | 全部通过，400 INVALID_PARAMETER |
| T06 未登录查课程 | 通过，401 UNAUTHORIZED |
| T07/T08 课程 3 条、字段/顺序/数值 | 通过，CS001/002/004，CS003 不在 |
| T09/T11 会话保持、失败登录使旧会话失效 | 通过 |
| T12 DAO 4 门 / Service 3 门，Student 无密码 | 通过 |
| T13 干净构建 | 通过 |
| T14 CS003 remaining 改 1→出现、恢复 0→消失 | 通过，已恢复统一数据 |
| T15 停 MySQL→500 INTERNAL_ERROR，恢复→200 | 通过，已恢复数据库 |
| 扩展：全部 remaining=0 | 通过，接口空列表 + 前端空状态 |
| Edge 浏览器真实页面测试 | 通过，登录/课程/错误密码/清 Cookie 均正常 |
| 精确匹配（学号/密码带尾空格）、中文 UTF-8 | 通过 |
| 四个 ZIP 结构与内容 | 已重新生成并核对顶层目录 |

## 运行截图
归档在 `screenshots/`，仅含虚构教学数据，不含真实隐私或会话标识：
- `01_login.png`：登录页
- `02_courses_zhangsan.png` / `02_courses_lisi.png`：两个账号的课程页，右上角分别显示“欢迎，张三 / 李四”，均为三行课程
- `03_wrong_password.png`：错误密码提示
- `04_session_expired.png`：清 Cookie 后跳回登录页并提示重新登录
- `05_empty.png`：暂无可选课程空状态

## 已知问题 / 环境备注
- 功能层面暂无已知缺陷；T01–T15 及扩展场景均已通过。
- 本机原 MySQL 系统服务因 `Data\auto.cnf` 权限问题未使用，改用独立数据目录实例；这不影响实验，但每次开机需按 `db/README.md` 手动启动。
- 本机保留的 Tomcat 9 / JDK 21 与本实验无关，实验必须使用 Tomcat 10.1.62 / JDK 17。
- 真实数据库密码只在本机环境变量和 `setenv.bat` 中；仓库内仅保留占位符，未上传真实凭证或会话 ID。

## GitHub 仓库
- 地址：`https://github.com/Yunbuqingluan/course-system-lab1`（公开，`main` 分支）。
- 指南 12.1 建议私有，这里设为公开以便教师直接访问完整项目与四个 ZIP；如教师另有要求可再改回私有并授权。
- 仓库根目录包含 `pom.xml`、`README.md`、`db/`、`src/`、四个 ZIP、`screenshots/` 与 `.gitignore`；不含 `target/`、JDK/Tomcat、IDE 缓存、第三方 JAR 或真实凭证。
