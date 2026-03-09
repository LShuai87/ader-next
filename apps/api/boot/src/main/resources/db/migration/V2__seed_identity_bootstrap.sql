insert into org_company (
  id,
  code,
  name,
  status
) values (
  1,
  'ADER',
  'Ader Demo',
  'ENABLED'
) on conflict (code) do nothing;

insert into iam_role (
  id,
  org_id,
  role_code,
  role_name,
  status,
  remark
) values
  (1001, 1, 'SYS_ADMIN', '系统管理员', 'ENABLED', 'Week 1 默认管理员角色'),
  (1002, 1, 'SALES_CLERK', '销售员', 'ENABLED', 'Week 1 销售联调角色'),
  (1003, 1, 'WAREHOUSE_CLERK', '仓库员', 'ENABLED', 'Week 1 仓库联调角色')
on conflict (org_id, role_code) do nothing;

insert into iam_permission (
  id,
  perm_code,
  perm_name,
  perm_type,
  resource_key
) values
  (2001, 'dashboard.home.page', '工作台首页', 'PAGE', 'page.dashboard.home'),
  (2002, 'system.role.page', '角色管理页', 'PAGE', 'page.system.role.list'),
  (2003, 'sales.order.page', '销售订单页', 'PAGE', 'page.sales.order.list'),
  (2004, 'inventory.txn.page', '库存事务页', 'PAGE', 'page.inventory.txn.list'),
  (2005, 'inventory.balance.page', '库存余额页', 'PAGE', 'page.inventory.balance.list'),
  (2011, 'system.role.create', '角色创建', 'ACTION', 'action.system.role.create'),
  (2012, 'system.role.edit', '角色编辑', 'ACTION', 'action.system.role.edit'),
  (2013, 'sales.order.create', '销售订单新建', 'ACTION', 'action.sales.order.create'),
  (2014, 'sales.order.export', '销售订单导出', 'ACTION', 'action.sales.order.export'),
  (2015, 'inventory.txn.create', '库存事务新建', 'ACTION', 'action.inventory.txn.create'),
  (2016, 'inventory.txn.export', '库存事务导出', 'ACTION', 'action.inventory.txn.export'),
  (2017, 'inventory.balance.export', '库存余额导出', 'ACTION', 'action.inventory.balance.export')
on conflict (perm_code) do nothing;

insert into iam_permission_resource (
  id,
  resource_key,
  resource_name,
  resource_type,
  module_key,
  parent_resource_key,
  route_name,
  perm_code,
  icon,
  sort_order,
  visible,
  enabled
) values
  (3001, 'menu.dashboard', '工作台', 'menu', 'dashboard', null, null, null, 'pi pi-home', 10, true, true),
  (3002, 'menu.dashboard.home', '工作台首页', 'menu', 'dashboard', 'menu.dashboard', 'dashboard.home', 'dashboard.home.page', 'pi pi-home', 11, true, true),
  (3003, 'page.dashboard.home', '工作台首页页面', 'page', 'dashboard', 'menu.dashboard.home', 'dashboard.home', 'dashboard.home.page', null, 12, true, true),
  (3010, 'menu.system', '系统管理', 'menu', 'system', null, null, null, 'pi pi-cog', 20, true, true),
  (3011, 'menu.system.roles', '角色管理', 'menu', 'system', 'menu.system', 'system.role.list', 'system.role.page', 'pi pi-id-card', 21, true, true),
  (3012, 'page.system.role.list', '角色管理列表页', 'page', 'system', 'menu.system.roles', 'system.role.list', 'system.role.page', null, 22, true, true),
  (3013, 'action.system.role.create', '角色创建按钮', 'action', 'system', 'page.system.role.list', null, 'system.role.create', null, 23, true, true),
  (3014, 'action.system.role.edit', '角色编辑按钮', 'action', 'system', 'page.system.role.list', null, 'system.role.edit', null, 24, true, true),
  (3020, 'menu.sales', '销售', 'menu', 'sales', null, null, null, 'pi pi-shopping-cart', 30, true, true),
  (3021, 'menu.sales.orders', '销售订单', 'menu', 'sales', 'menu.sales', 'sales.order.list', 'sales.order.page', 'pi pi-file', 31, true, true),
  (3022, 'page.sales.order.list', '销售订单列表页', 'page', 'sales', 'menu.sales.orders', 'sales.order.list', 'sales.order.page', null, 32, true, true),
  (3023, 'action.sales.order.create', '销售订单新建按钮', 'action', 'sales', 'page.sales.order.list', null, 'sales.order.create', null, 33, true, true),
  (3024, 'action.sales.order.export', '销售订单导出按钮', 'action', 'sales', 'page.sales.order.list', null, 'sales.order.export', null, 34, true, true),
  (3025, 'field.sales.order.amount', '销售订单金额字段', 'field', 'sales', 'page.sales.order.list', null, null, null, 35, true, true),
  (3026, 'data-scope.sales.order', '销售订单数据范围', 'data-scope', 'sales', 'page.sales.order.list', null, null, null, 36, true, true),
  (3030, 'menu.inventory', '库存', 'menu', 'inventory', null, null, null, 'pi pi-box', 40, true, true),
  (3031, 'menu.inventory.txns', '库存事务', 'menu', 'inventory', 'menu.inventory', 'inventory.txn.list', 'inventory.txn.page', 'pi pi-arrow-right-arrow-left', 41, true, true),
  (3032, 'page.inventory.txn.list', '库存事务列表页', 'page', 'inventory', 'menu.inventory.txns', 'inventory.txn.list', 'inventory.txn.page', null, 42, true, true),
  (3033, 'action.inventory.txn.create', '库存事务新建按钮', 'action', 'inventory', 'page.inventory.txn.list', null, 'inventory.txn.create', null, 43, true, true),
  (3034, 'action.inventory.txn.export', '库存事务导出按钮', 'action', 'inventory', 'page.inventory.txn.list', null, 'inventory.txn.export', null, 44, true, true),
  (3035, 'data-scope.inventory.txn', '库存事务数据范围', 'data-scope', 'inventory', 'page.inventory.txn.list', null, null, null, 45, true, true),
  (3036, 'menu.inventory.balance', '库存余额', 'menu', 'inventory', 'menu.inventory', 'inventory.balance.list', 'inventory.balance.page', 'pi pi-database', 46, true, true),
  (3037, 'page.inventory.balance.list', '库存余额列表页', 'page', 'inventory', 'menu.inventory.balance', 'inventory.balance.list', 'inventory.balance.page', null, 47, true, true),
  (3038, 'action.inventory.balance.export', '库存余额导出按钮', 'action', 'inventory', 'page.inventory.balance.list', null, 'inventory.balance.export', null, 48, true, true),
  (3039, 'data-scope.inventory.balance', '库存余额数据范围', 'data-scope', 'inventory', 'page.inventory.balance.list', null, null, null, 49, true, true)
on conflict (resource_key) do nothing;

insert into iam_role_permission (
  id,
  role_id,
  permission_id
) values
  (4001, 1001, 2001),
  (4002, 1001, 2002),
  (4003, 1001, 2003),
  (4004, 1001, 2004),
  (4005, 1001, 2005),
  (4006, 1001, 2011),
  (4007, 1001, 2012),
  (4008, 1001, 2013),
  (4009, 1001, 2014),
  (4010, 1001, 2015),
  (4011, 1001, 2016),
  (4012, 1001, 2017),
  (4013, 1002, 2001),
  (4014, 1002, 2003),
  (4015, 1002, 2013),
  (4016, 1002, 2014),
  (4017, 1003, 2001),
  (4018, 1003, 2004),
  (4019, 1003, 2005),
  (4020, 1003, 2015),
  (4021, 1003, 2016),
  (4022, 1003, 2017)
on conflict (role_id, permission_id) do nothing;

insert into iam_role_resource_grant (
  id,
  role_id,
  resource_key,
  grant_type
) values
  (5001, 1001, 'menu.dashboard', 'MENU'),
  (5002, 1001, 'menu.dashboard.home', 'MENU'),
  (5003, 1001, 'page.dashboard.home', 'PAGE'),
  (5004, 1001, 'menu.system', 'MENU'),
  (5005, 1001, 'menu.system.roles', 'MENU'),
  (5006, 1001, 'page.system.role.list', 'PAGE'),
  (5007, 1001, 'action.system.role.create', 'ACTION'),
  (5008, 1001, 'action.system.role.edit', 'ACTION'),
  (5009, 1001, 'menu.sales', 'MENU'),
  (5010, 1001, 'menu.sales.orders', 'MENU'),
  (5011, 1001, 'page.sales.order.list', 'PAGE'),
  (5012, 1001, 'action.sales.order.create', 'ACTION'),
  (5013, 1001, 'action.sales.order.export', 'ACTION'),
  (5014, 1001, 'menu.inventory', 'MENU'),
  (5015, 1001, 'menu.inventory.txns', 'MENU'),
  (5016, 1001, 'page.inventory.txn.list', 'PAGE'),
  (5017, 1001, 'action.inventory.txn.create', 'ACTION'),
  (5018, 1001, 'action.inventory.txn.export', 'ACTION'),
  (5019, 1001, 'menu.inventory.balance', 'MENU'),
  (5020, 1001, 'page.inventory.balance.list', 'PAGE'),
  (5021, 1001, 'action.inventory.balance.export', 'ACTION'),
  (5022, 1002, 'menu.dashboard', 'MENU'),
  (5023, 1002, 'menu.dashboard.home', 'MENU'),
  (5024, 1002, 'page.dashboard.home', 'PAGE'),
  (5025, 1002, 'menu.sales', 'MENU'),
  (5026, 1002, 'menu.sales.orders', 'MENU'),
  (5027, 1002, 'page.sales.order.list', 'PAGE'),
  (5028, 1002, 'action.sales.order.create', 'ACTION'),
  (5029, 1002, 'action.sales.order.export', 'ACTION'),
  (5030, 1003, 'menu.dashboard', 'MENU'),
  (5031, 1003, 'menu.dashboard.home', 'MENU'),
  (5032, 1003, 'page.dashboard.home', 'PAGE'),
  (5033, 1003, 'menu.inventory', 'MENU'),
  (5034, 1003, 'menu.inventory.txns', 'MENU'),
  (5035, 1003, 'page.inventory.txn.list', 'PAGE'),
  (5036, 1003, 'action.inventory.txn.create', 'ACTION'),
  (5037, 1003, 'action.inventory.txn.export', 'ACTION'),
  (5038, 1003, 'menu.inventory.balance', 'MENU'),
  (5039, 1003, 'page.inventory.balance.list', 'PAGE'),
  (5040, 1003, 'action.inventory.balance.export', 'ACTION')
on conflict (role_id, resource_key, grant_type) do nothing;

insert into iam_role_field_policy (
  id,
  role_id,
  field_resource_key,
  policy_value
) values
  (6001, 1001, 'field.sales.order.amount', 'EDITABLE'),
  (6002, 1002, 'field.sales.order.amount', 'EDITABLE')
on conflict (role_id, field_resource_key) do nothing;

insert into iam_role_data_scope_rule (
  id,
  role_id,
  scope_resource_key,
  scope_type,
  scope_value
) values
  (7001, 1001, 'data-scope.sales.order', 'ALL', 'ALL'),
  (7002, 1001, 'data-scope.inventory.txn', 'ALL', 'ALL'),
  (7003, 1001, 'data-scope.inventory.balance', 'ALL', 'ALL'),
  (7004, 1002, 'data-scope.sales.order', 'SELF', 'SELF'),
  (7005, 1003, 'data-scope.inventory.txn', 'WAREHOUSE', 'WAREHOUSE'),
  (7006, 1003, 'data-scope.inventory.balance', 'WAREHOUSE', 'WAREHOUSE')
on conflict (role_id, scope_resource_key, scope_type) do nothing;
