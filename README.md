# dmbootAI

基于 Spring Boot 的后端基础脚手架，用于 AI 相关应用。由 dmboot 剥离业务模块后迁移而来：只保留基础层，业务代码后续再加。

## 技术栈

- Spring Boot 3.3.5 / Java 17
- Spring Security + JWT（jjwt 0.11.5），无状态鉴权，`@PreAuthorize` 方法级权限
- MyBatis-Plus 3.5.5（Spring Boot 3 starter），PostgreSQL
- Lombok

## 包含的基础能力

- 登录 / 验证码（连续失败 5 次后启用）/ 登录失败锁定 / 改密码 / 当前用户与菜单树接口（`/api/auth/**`）
- RBAC：用户、角色、权限（目录/菜单/按钮三级，`sys_permission` 即动态菜单数据源）管理接口（`/api/system/**`）
- 审计日志：登录与系统管理操作服务端落库，可分页查询
- 统一响应包装 `Result<T>` + 全局异常处理（401/403/400/404/500 统一 JSON）
- MyBatis-Plus 分页插件、审计字段自动填充（created/updated by/at）、逻辑删除
- 启动横幅日志（端口 / 数据库 / 存储目录，不打印密钥）

## 不包含

原 dmboot 的业务模块（数据集、标注、训练、模型、推理、WebGIS、分片上传会话等）已全部剥离；字典（dict）模块原项目本就没有，如需后续新增。

## 运行

前置：JDK 17、PostgreSQL（建库 `dm_boot_ai`）。

```bash
export DB_URL='jdbc:postgresql://localhost:5432/dm_boot_ai?currentSchema=public&stringtype=unspecified'
export DB_USERNAME=postgres
export DB_PASSWORD='<your-password>'
export JWT_SECRET='<at-least-32-bytes-random-string>'
./mvnw spring-boot:run
```

启动时自动执行 `schema.sql` + `data.sql`（建表 + 种子，幂等）。种子账号：`admin / Admin@123`、`user / User@123`，**首次登录后立即修改密码**。

> 注意：`JWT_SECRET` 未设置时，签发/校验 Token 会失败，这是故意的安全默认，不要把真实密钥写进仓库。

## 约定

- Java 包根暂沿用 `com.example.dmboot`（与原项目一致，降低迁移成本）；如需改名再统一重构。
- 新增业务模块按现有分层：`controller → service/impl → mapper → entity`，DTO 入、VO 出；新菜单/按钮权限往 `sys_permission` 种子里加行并给角色授权。
- 接口统一返回 `Result<T>`；可预期错误抛 `IllegalArgumentException`（400）或 `ResourceNotFoundException`（404）。
