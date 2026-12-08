-- dmbootAI 种子数据：管理员账号 + 角色 + 系统管理权限（可重复执行，ON CONFLICT DO NOTHING）
-- 管理员账号：admin，初始密码 Admin@123（首次登录后请立即修改）；普通用户 user / User@123
INSERT INTO sys_role (id, role_name, role_key) VALUES
  (1, '系统管理员', 'admin'),
  (2, '普通用户', 'user')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_permission (id, parent_id, name, type, perms, path, component) VALUES
  (1, 0, '系统管理', 1, NULL, '/system', NULL),
  (2, 1, '用户管理', 2, 'system:user:view', '/system/users', 'UserManagement'),
  (3, 2, '新增用户', 3, 'system:user:add', NULL, NULL),
  (4, 2, '编辑用户', 3, 'system:user:edit', NULL, NULL),
  (5, 2, '删除用户', 3, 'system:user:delete', NULL, NULL),
  (6, 1, '角色管理', 2, 'system:role:view', '/system/roles', 'RoleManagement'),
  (7, 6, '新增角色', 3, 'system:role:add', NULL, NULL),
  (8, 6, '编辑角色', 3, 'system:role:edit', NULL, NULL),
  (9, 6, '删除角色', 3, 'system:role:delete', NULL, NULL),
  (10, 1, '权限管理', 2, 'system:permission:view', '/system/permissions', 'PermissionManagement'),
  (11, 10, '新增权限', 3, 'system:permission:add', NULL, NULL),
  (12, 10, '编辑权限', 3, 'system:permission:edit', NULL, NULL),
  (13, 10, '删除权限', 3, 'system:permission:delete', NULL, NULL),
  (14, 1, '用户使用日志', 2, 'system:audit:view', '/system/audit', 'AuditLog')
ON CONFLICT (id) DO NOTHING;

-- 角色-权限：管理员拥有全部权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission
ON CONFLICT DO NOTHING;

-- 管理员用户（密码为 BCrypt 哈希，初始密码 admin/Admin@123，user/User@123（首次登录后请立即修改））
INSERT INTO sys_user (id, username, password, nickname, status) VALUES
  (1, 'admin', '$2b$10$f4Jr1ad1eIrKa5WUlJ9P0OF5Cmy9HmjrDdN5T4C0JvgWaE2gt0hhO', '系统管理员', 1),
  (2, 'user', '$2b$10$cWRUsSdyMoPFAHtpMCceP.TaOlPfehjW.9oD4wZ106yUwAK9Jel6q', '普通用户', 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2)
ON CONFLICT DO NOTHING;

-- 让自增序列跳过种子 ID，避免后续插入主键冲突
SELECT setval(pg_get_serial_sequence('sys_user', 'id'), GREATEST((SELECT MAX(id) FROM sys_user), 1));
SELECT setval(pg_get_serial_sequence('sys_role', 'id'), GREATEST((SELECT MAX(id) FROM sys_role), 1));
SELECT setval(pg_get_serial_sequence('sys_permission', 'id'), GREATEST((SELECT MAX(id) FROM sys_permission), 1));
