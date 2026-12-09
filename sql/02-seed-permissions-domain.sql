-- Day 1 种子脚本（手工执行版；内容与 src/main/resources/data.sql 的 Day 1 段一致，启动时自动执行）

-- ============================================================
-- Day 1（2026-12-09）：AI 中台 + 绿色建筑 菜单权限种子（ID 从 100 起）
-- 与 sys_permission 三级结构对齐（type 1目录/2菜单/3按钮）；幂等：ON CONFLICT DO NOTHING。
-- 角色-权限授权必须在新权限插入之后执行（下方 SELECT 全量授权覆盖新行）。
-- ============================================================
INSERT INTO sys_permission (id, parent_id, name, type, perms, path, component) VALUES
  (100, 0,   'AI 中台',       1, NULL,                   '/ai',            NULL),
  (101, 100, '业务域配置',    2, 'ai:domain:view',       '/ai/domains',    'AiDomainConfig'),
  (102, 101, '新增业务域',    3, 'ai:domain:add',        NULL,             NULL),
  (103, 101, '编辑业务域',    3, 'ai:domain:edit',       NULL,             NULL),
  (104, 101, '删除业务域',    3, 'ai:domain:delete',     NULL,             NULL),
  (110, 100, '知识库管理',    2, 'ai:knowledge:view',    '/ai/knowledge',  'AiKnowledge'),
  (111, 110, '上传文档',      3, 'ai:knowledge:upload',  NULL,             NULL),
  (112, 110, '删除文档',      3, 'ai:knowledge:delete',  NULL,             NULL),
  (113, 110, '检索测试',      3, 'ai:knowledge:search',  NULL,             NULL),
  (120, 100, '用量统计',      2, 'ai:usage:view',        '/ai/usage',      'AiTokenUsage'),
  (130, 100, 'AI 对话',       2, 'ai:copilot:view',      '/ai/copilot',    'AiCopilot'),
  (200, 0,   '绿色建筑',      1, NULL,                   '/green',         NULL),
  (201, 200, '建筑能耗数据',  2, 'green:energy:view',    '/green/energy',  'GreenEnergy'),
  (202, 200, '建筑环境数据',  2, 'green:env:view',       '/green/env',     'GreenEnv'),
  (203, 200, '建筑详情',      2, 'green:building:view',  '/green/buildings', 'GreenBuildings')
ON CONFLICT (id) DO NOTHING;

-- 角色-权限：管理员拥有全部权限（含本次新增，须在上面的权限插入之后）
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission
ON CONFLICT DO NOTHING;

-- 首批业务域：绿色建筑（Text2SQL 一期开启，其余域默认关）
INSERT INTO ai_domain_config (domain_id, name, description, enabled, default_model_tier, text2sql_enabled)
VALUES ('green-building', '绿色智慧健康建筑', '绿色建筑业务包：能耗/环境交叉归因、绿健评估、ROI 估算、数据溯源', 1, 'fast', 1)
ON CONFLICT (domain_id) DO NOTHING;

-- 让自增序列跳过种子 ID
SELECT setval(pg_get_serial_sequence('sys_permission', 'id'), GREATEST((SELECT MAX(id) FROM sys_permission), 1));
