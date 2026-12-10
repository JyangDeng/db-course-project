# 大学生编程竞赛评测系统（数据库课程设计）

用 Java + JDBC + MySQL 实现的编程竞赛评测系统后台模块，覆盖用户注册登录、题目浏览、代码提交、判题结果回写、排行榜与通过率统计。

重点在**数据库设计**与**分层结构**：六张表 + 两个视图，应用层按 entity / mapper / service 三层拆分。

作者：邓鉴洋、冯敬贻、蔺钶童、孟琪

---

## 技术栈

| 层 | 技术 |
|---|---|
| 语言 | Java 8+ |
| 数据访问 | 原生 JDBC + `PreparedStatement` |
| 数据库 | MySQL 5.7+ / 8.0+ |
| 构建 | `javac` 直接编译（无 Maven/Gradle 依赖） |

---

## 目录结构

```
.
├── lib/                     JDBC 驱动（mysql-connector-j-8.0.33.jar）
├── sql/
│   ├── create.sql           建库 + 建表 + 视图（唯一 DDL 来源）
│   └── init.sql             演示数据（需在 create.sql 之后执行）
└── src/
    ├── Main.java            演示入口
    ├── entity/              实体：User / Problem / Submission / ProblemStatistics
    ├── mapper/              数据访问：DBUtil + 各表 Mapper
    └── service/             业务逻辑：UserService / ProblemService / SubmissionService
```

---

## 数据库设计

### 表

| 表 | 说明 | 关键约束 |
|---|---|---|
| `users` | 用户 | `username` 唯一 |
| `contests` | 比赛 | `creator_id` 外键 → users，`ON DELETE CASCADE` |
| `user_contests` | 报名关系 | 联合唯一键 `(user_id, contest_id)` 防重复报名 |
| `problems` | 题目 | `created_by` 外键 → users，**`ON DELETE SET NULL`** |
| `submissions` | 提交记录 | 外键 → users / problems，`ON DELETE CASCADE` |
| `judgements` | 判题明细 | 外键 → submissions，每个测试点一条 |

两处值得说明的设计：

1. **外键删除语义刻意区分。** 报名记录跟着用户/比赛删除（`CASCADE`）；题目作者注销时题目必须保留，只把作者置空（`SET NULL`）。两者语义不同，不能套用同一个默认策略。
2. **判题明细单独建表。** `submissions` 存整次提交的总状态，`judgements` 按测试点存明细。单测试点时二者可以合并，但多测试点若塞进主表，只能拼字符串或加 N 列。原始测试输入/期望输出不入库——体积大且存在题目泄漏风险。

### 视图

| 视图 | 用途 |
|---|---|
| `user_rank_view` | 排行榜：`COUNT(DISTINCT problem_id)` 保证同一题多次 AC 只计一次 |
| `problem_statistics_view` | 题目通过率：口径固定在数据库侧，应用层直接查 |

---

## 快速开始

### 1. 初始化数据库

```bash
mysql -u root -p < sql/create.sql
mysql -u root -p < sql/init.sql
```

### 2. 创建应用账号（不要用 root 连应用）

```sql
CREATE USER 'oj_user'@'localhost' IDENTIFIED BY '你的密码';
GRANT SELECT, INSERT, UPDATE, DELETE ON oj_system.* TO 'oj_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. 配置连接（环境变量，仓库内不保存任何凭据）

| 变量 | 是否必填 | 默认值 |
|---|---|---|
| `OJ_DB_URL` | 否 | `jdbc:mysql://localhost:3306/oj_system` |
| `OJ_DB_USER` | 否 | `oj_user` |
| `OJ_DB_PASSWORD` | **是** | 无，未设置时启动即报错 |

macOS / Linux：

```bash
export OJ_DB_PASSWORD='你的密码'
```

Windows PowerShell：

```powershell
$env:OJ_DB_PASSWORD = "你的密码"
```

> 仓库历史中曾提交过数据库口令，该口令已作废。请勿把密码写回代码或提交到版本库。

### 4. 编译与运行

macOS / Linux（类路径用 `:`）：

```bash
mkdir -p out
javac -encoding UTF-8 -cp lib/mysql-connector-j-8.0.33.jar -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-8.0.33.jar" Main
```

Windows PowerShell（类路径用 `;`）：

```powershell
mkdir out
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object -ExpandProperty FullName
javac -encoding UTF-8 -cp "lib/mysql-connector-j-8.0.33.jar" -d out $files
java -cp "out;lib/mysql-connector-j-8.0.33.jar" Main
```

也可直接用 IntelliJ IDEA / Eclipse 导入项目根目录，把 `lib/` 下的 jar 加为依赖，运行 `Main`。

---

## 已知限制

这些都是有意保留的课程项目简化，不是遗漏：

- **口令明文存储。** 演示用；生产必须改为加盐哈希（BCrypt / Argon2）并搭配安全会话机制。
- **无连接池。** 每次请求 `DriverManager.getConnection`，建连开销远大于查询本身；生产应接入 HikariCP。
- **无显式事务。** 目前每条语句自动提交；「提交代码 + 更新统计」这类组合操作需要在同一事务内完成。
- **无沙箱判题。** 本模块只负责数据模型与业务逻辑，真正的判题引擎（容器隔离、资源限制、超时控制）不在范围内。
- **Mapper 返回 void / 抛异常，没有统一的结果封装。** 规模再大应引入统一响应对象。

---

## 变更记录

- 修复 `User.java` 为空文件导致编译失败
- `problem_statistics.java` / `problem_statistic_Mapper.java` 重命名为与 public 类名一致
- 补齐 `Main.java`、`ProblemStatisticsMapper` 缺失的 import
- `ProblemStatistics.problemId` 由 `Long` 改为 `int`，与 `problems.problem_id` 类型对齐
- 统一字段命名：`submit_time` / `exec_time_ms` / `memory_kb`，修正 Mapper 中的列名错位
- 新增 `problem_statistics_view`，补齐统计功能依赖的视图
- `create.sql` 合并为唯一 DDL 来源，`init.sql` 只负责演示数据，支持重复执行
- 数据库凭据改为环境变量，移除代码中的硬编码口令
- `submit()` 返回真实 `submission_id`，`Main` 不再硬编码主键
- SQL 异常改为向上抛出，不再「打印堆栈后继续」
