# db-course-project-user-auth-problem-list

数据库课程设计：大学生编程竞赛评测系统

负责成员：蔺钶童 1120242181

负责功能：

- 用户注册
- 用户登录
- 浏览题目列表
- 需求分析文档

运行说明：

1. 先在 MySQL 中执行 `sql/init.sql`，创建所需表和测试数据。
2. 确认 `src/mapper/DBUtil.java` 中的数据库地址、用户名和密码正确。
3. 编译运行：

```bash
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-8.0.33.jar" Main
```

说明：本模块演示课程设计中的数据库 CRUD 和查询逻辑。为了直观，密码字段直接保存明文；真实系统应改为加盐哈希。
