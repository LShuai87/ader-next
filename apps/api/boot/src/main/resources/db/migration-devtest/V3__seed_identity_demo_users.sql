insert into iam_user (
  id,
  org_id,
  username,
  password_hash,
  display_name,
  status,
  email
) values
  (8001, 1, 'admin', '$2a$10$ApRr0YPkElpeXcaf5xKGDOZNUvET74TL7C47rvpErxcbXMkROuxU6', '系统管理员', 'ENABLED', 'admin@ader.local'),
  (8002, 1, 'sales', '$2a$10$Hl/mj1X3nayEE/geaJ4i2OuTtwM/RZlozBwc78sFpduVmA1HJtQXC', '销售员', 'ENABLED', 'sales@ader.local'),
  (8003, 1, 'warehouse', '$2a$10$bRzgJFzmZrnK1ztWGXUdUOldjAddYAz883krGs5vnxvEdFJSNwJLC', '仓库员', 'ENABLED', 'warehouse@ader.local')
on conflict (org_id, username) do nothing;

insert into iam_user_role (
  id,
  user_id,
  role_id
) values
  (9001, 8001, 1001),
  (9002, 8002, 1002),
  (9003, 8003, 1003)
on conflict (user_id, role_id) do nothing;
