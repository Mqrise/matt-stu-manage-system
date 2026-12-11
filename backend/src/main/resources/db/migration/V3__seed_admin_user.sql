-- 预置管理员账号：用户名 admin，密码 123456（BCrypt）。
INSERT INTO user_account (username, password_hash, display_name, role, enabled)
VALUES ('admin', '$2a$10$m4SrbocBYfRPKgvJgp5qsOnSaCM9LyoVBgW0/wrdsBYD923SE8Ssa', '系统管理员', 'ADMIN', 1);
