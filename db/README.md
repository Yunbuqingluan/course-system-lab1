# 数据库说明

## 产品与版本
- MySQL Server 9.6.0（本机独立实例，非系统服务；Tomcat 之外单独运行）。
- JDBC 驱动：`com.mysql:mysql-connector-j:9.4.0`（已在 `pom.xml` 固定版本，随 WAR 打包）。

## 安装或启动步骤
- 通用：按 MySQL 官方安装器或系统包管理器安装 MySQL 8+/9.x，确保服务监听 `localhost:3306`，字符集支持 utf8mb4。
- 本机：使用已安装的 MySQL 9.6 二进制，因原系统服务的 `auto.cnf` 权限问题，改用独立数据目录进程。启动命令：
  ```bash
  "D:/MySQL/bin/mysqld.exe" --no-defaults --basedir="D:/MySQL" \
    --datadir="D:/MySQL/Data_petclinic" --port=3306 --mysqlx=0 --console
  ```
  停止：`"D:/MySQL/bin/mysqladmin.exe" --no-defaults -u root shutdown`
- 数据库服务必须独立于 Tomcat 运行；修改连接环境变量后需重启 Tomcat 进程。

## 初始化
1. 启动 MySQL 服务。
2. 执行 `db/init.sql`（可重复执行，只覆盖实验数据行，不删除非实验数据）：
   ```bash
   mysql -u root -p < db/init.sql
   ```
3. 创建仅能访问本库的专用账号（示例，密码请自行替换，不要提交到仓库）：
   ```sql
   CREATE USER IF NOT EXISTS 'course_app'@'localhost' IDENTIFIED BY '<your-db-password>';
   GRANT SELECT ON course_system.* TO 'course_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

## 连接配置（通过 Tomcat 进程环境变量传入）
| 变量 | 示例 |
|---|---|
| `COURSE_DB_URL` | `jdbc:mysql://localhost:3306/course_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai` |
| `COURSE_DB_USER` | `course_app` |
| `COURSE_DB_PASSWORD` | `<your-db-password>`（仅占位，真实值放在本机环境变量或 `setenv.bat`） |

DAO 从上述环境变量读取配置，连接推迟到查询时建立；代码里不写死任何地址、账号或密码。
不要求使用管理员账号运行 Web 应用。

## 连接测试
```bash
mysql -u course_app -p -e "USE course_system; SELECT COUNT(*) FROM students; SELECT COUNT(*) FROM courses;"
```
应输出 2 和 4。

## 统一数据
- 学生：`20260001/张三/demo123`、`20260002/李四/demo456`
- 课程：CS001 Web应用开发 3/40/15、CS002 计算机网络 4/50/8、CS003 数据库原理 3/40/0、CS004 操作系统 4/60/20

> 全部为虚构教学数据，不使用真实教务系统或真实学生账号。
