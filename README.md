# 大学生编程竞赛评测系统（数据库课程设计）

这是一个用于演示数据库 CRUD 和查询逻辑的简易评测系统模块，包含用户注册/登录、题目浏览与提交相关的基础功能，适合作为课程设计示例与练习项目。

作者：邓鉴洋,冯敬贻,蔺钶童,孟琪.

**主要功能**
- 用户注册与登录（演示认证流程）
- 浏览题目列表与查看题目详情
- 提交记录与统计（简化版）

**运行前准备**
- 已安装 MySQL，并能使用具有建表权限的账号。
- 将 JDBC 驱动放到 `lib/` 下（仓库已包含 `lib/mysql-connector-j-8.0.33.jar` 的引用）。

**初始化数据库**
- 在 MySQL 中执行初始化脚本： [sql/init.sql](sql/init.sql)

**配置数据库连接**
- 编辑数据库连接信息： [src/mapper/DBUtil.java](src/mapper/DBUtil.java)，修改 URL、用户名和密码以匹配本地环境。

**编译与运行（Windows PowerShell）**
```powershell
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object -ExpandProperty FullName
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d out $files
java -cp "out;lib/mysql-connector-j-8.0.33.jar" Main
```

在类路径上，Windows 使用分号 `;` 分隔，Linux/macOS 使用冒号 `:`。如果使用 IDE（如 IntelliJ IDEA 或 Eclipse），可直接导入项目并配置依赖运行 `Main`。

**项目结构概览**
- `src/`：源代码目录
	- `Main.java`：程序入口
	- `entity/`：数据实体（`User.java`、`Problem.java`、`Submission.java`、`problem_statistics.java`）
	- `mapper/`：数据库操作类（`DBUtil.java`、各表 Mapper）
	- `service/`：业务逻辑层（`UserService.java`、`ProblemService.java`、`SubmissionService.java`）
- `sql/`：建表与初始化数据脚本（`create.sql`、`init.sql`）
- `lib/`：第三方依赖（JDBC 驱动）

**安全说明**
- 为简化演示，密码以明文形式保存在示例中，真实系统必须使用带盐哈希（例如 BCrypt）存储密码并采用安全的认证机制。
