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

前置：JDK 17、PostgreSQL。

### 数据库初始化流程

数据库本身**不会**由代码创建，必须先手工建库；建表和种子数据由 Spring Boot 框架在启动时自动执行（项目里没有自定义初始化代码，机制见下方第 3 步）。

**第 1 步：手工建库**

在 PostgreSQL 中执行（或用 pgAdmin 图形界面新建数据库）：

```sql
CREATE DATABASE dm_boot_ai;
```

库名必须与连接串一致（默认 `dm_boot_ai`，见 `application.yaml` 的 `spring.datasource.url`）。库不存在时应用连接失败、无法启动。

**第 2 步：设置环境变量**

连接信息与密钥全部走环境变量，仓库内不写真实密码：

```bash
export DB_URL='jdbc:postgresql://localhost:5432/dm_boot_ai?currentSchema=public&stringtype=unspecified'
export DB_USERNAME=postgres
export DB_PASSWORD='<your-password>'
export JWT_SECRET='<at-least-32-bytes-random-string>'
```

`DB_URL` / `DB_USERNAME` 有本地默认值（上行即默认值），本机开发可省略；`DB_PASSWORD` 与 `JWT_SECRET` 无默认值，必须设置。

**第 3 步：启动，框架自动建表 + 灌种子**

```bash
./mvnw spring-boot:run
```

`application.yaml` 配置了 `spring.sql.init.mode: always`，Spring Boot 启动时按固定顺序自动执行 classpath 下的两个脚本：

1. `src/main/resources/schema.sql` —— 建表：系统表（用户/角色/权限/审计）+ 6 张 AI 表（`ai_domain_config`、`ai_knowledge_doc`、`ai_knowledge_chunk`、`ai_chat_session`、`ai_chat_message`、`ai_token_usage`）。全部 `CREATE TABLE IF NOT EXISTS`，重复启动不报错、不重建。
2. `src/main/resources/data.sql` —— 种子：初始账号、角色、菜单权限（AI 中台菜单 ID 从 100 起）。全部 `ON CONFLICT DO NOTHING`，重复启动不重复插入。

配置了 `continue-on-error: true`：单条 SQL 失败不中断启动（pgvector 扩展装不了时靠此兜底，向量列退化为 `REAL[]`）。代价是失败可能静默，首次启动后请按下方第 4 步验证。

**第 4 步：验证初始化结果**

```sql
-- 应能看到 sys_* 系统表与 6 张 ai_* 表
\dt
-- pgvector：extname 应为 vector；ai_knowledge_chunk.embedding 应为 vector(1024) 并有 HNSW 索引
-- （装不了扩展时 embedding 为 REAL[]，属预期退化，Day 7 走应用内余弦）
SELECT extname FROM pg_extension WHERE extname = 'vector';
```

仓库 `sql/` 目录下有同内容的手工脚本（`00-pgvector-check.sql` 验证、`01-schema-ai-green.sql` 建表、`02-seed-permissions-domain.sql` 种子、`03-pgvector-fallback.sql` 退化说明），供手工核对或排障时按序执行；正常启动不需要手工跑。

种子账号：`admin / Admin@123`、`user / User@123`，**首次登录后立即修改密码**。

> 注意：`JWT_SECRET` 未设置时，签发/校验 Token 会失败，这是故意的安全默认，不要把真实密钥写进仓库。
>
> 历史清理：2026-12-11 之前的版本会建 `bld_energy_record` / `bld_env_record` 两张表及绿色建筑菜单（200–203）。若本机已用旧版启动过，需手工清理：`DROP TABLE bld_energy_record; DROP TABLE bld_env_record;` 并删除 `sys_permission` 中 id 200–203 的行与 `ai_domain_config` 中 `green-building` 行。新代码不会再建它们，但也不会自动删除旧表。

## 约定

- Java 包根暂沿用 `com.example.dmboot`（与原项目一致，降低迁移成本）；如需改名再统一重构。
- 新增业务模块按现有分层：`controller → service/impl → mapper → entity`，DTO 入、VO 出；新菜单/按钮权限往 `sys_permission` 种子里加行并给角色授权。
- 接口统一返回 `Result<T>`；可预期错误抛 `IllegalArgumentException`（400）或 `ResourceNotFoundException`（404）。
