create table if not exists org_company (
  id bigint primary key,
  code varchar(64) not null,
  name varchar(128) not null,
  status varchar(32) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create unique index if not exists uk_org_company_code on org_company(code);

create table if not exists iam_user (
  id bigint primary key,
  org_id bigint not null,
  username varchar(64) not null,
  password_hash varchar(255) not null,
  display_name varchar(128) not null,
  status varchar(32) not null,
  mobile varchar(32),
  email varchar(128),
  created_by bigint,
  created_at timestamptz not null default now(),
  updated_by bigint,
  updated_at timestamptz not null default now(),
  constraint fk_iam_user_org foreign key (org_id) references org_company(id)
);

create unique index if not exists uk_iam_user_org_username on iam_user(org_id, username);

create table if not exists iam_role (
  id bigint primary key,
  org_id bigint not null,
  role_code varchar(64) not null,
  role_name varchar(128) not null,
  status varchar(32) not null,
  remark varchar(500),
  created_by bigint,
  created_at timestamptz not null default now(),
  updated_by bigint,
  updated_at timestamptz not null default now(),
  constraint fk_iam_role_org foreign key (org_id) references org_company(id)
);

create unique index if not exists uk_iam_role_org_code on iam_role(org_id, role_code);

create table if not exists iam_permission (
  id bigint primary key,
  perm_code varchar(128) not null,
  perm_name varchar(128) not null,
  perm_type varchar(32) not null,
  resource_key varchar(128) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create unique index if not exists uk_iam_permission_code on iam_permission(perm_code);

create table if not exists iam_permission_resource (
  id bigint primary key,
  resource_key varchar(128) not null,
  resource_name varchar(128) not null,
  resource_type varchar(32) not null,
  module_key varchar(64) not null,
  parent_resource_key varchar(128),
  route_name varchar(128),
  perm_code varchar(128),
  icon varchar(128),
  sort_order integer not null default 0,
  visible boolean not null default true,
  enabled boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint uk_iam_permission_resource_key unique (resource_key),
  constraint fk_iam_permission_resource_parent foreign key (parent_resource_key) references iam_permission_resource(resource_key),
  constraint fk_iam_permission_resource_perm foreign key (perm_code) references iam_permission(perm_code)
);

create index if not exists idx_iam_permission_resource_parent on iam_permission_resource(parent_resource_key);
create index if not exists idx_iam_permission_resource_module_type on iam_permission_resource(module_key, resource_type);

create table if not exists iam_user_role (
  id bigint primary key,
  user_id bigint not null,
  role_id bigint not null,
  created_at timestamptz not null default now(),
  constraint fk_iam_user_role_user foreign key (user_id) references iam_user(id) on delete cascade,
  constraint fk_iam_user_role_role foreign key (role_id) references iam_role(id) on delete cascade
);

create unique index if not exists uk_iam_user_role on iam_user_role(user_id, role_id);
create index if not exists idx_iam_user_role_role on iam_user_role(role_id);

create table if not exists iam_role_permission (
  id bigint primary key,
  role_id bigint not null,
  permission_id bigint not null,
  created_at timestamptz not null default now(),
  constraint fk_iam_role_permission_role foreign key (role_id) references iam_role(id) on delete cascade,
  constraint fk_iam_role_permission_permission foreign key (permission_id) references iam_permission(id) on delete cascade
);

create unique index if not exists uk_iam_role_permission on iam_role_permission(role_id, permission_id);
create index if not exists idx_iam_role_permission_permission on iam_role_permission(permission_id);

create table if not exists iam_role_resource_grant (
  id bigint primary key,
  role_id bigint not null,
  resource_key varchar(128) not null,
  grant_type varchar(32) not null,
  created_at timestamptz not null default now(),
  constraint fk_iam_role_resource_grant_role foreign key (role_id) references iam_role(id) on delete cascade,
  constraint fk_iam_role_resource_grant_resource foreign key (resource_key) references iam_permission_resource(resource_key) on delete cascade
);

create unique index if not exists uk_iam_role_resource_grant on iam_role_resource_grant(role_id, resource_key, grant_type);
create index if not exists idx_iam_role_resource_grant_resource on iam_role_resource_grant(resource_key);

create table if not exists iam_role_field_policy (
  id bigint primary key,
  role_id bigint not null,
  field_resource_key varchar(128) not null,
  policy_value varchar(32) not null,
  created_at timestamptz not null default now(),
  constraint fk_iam_role_field_policy_role foreign key (role_id) references iam_role(id) on delete cascade,
  constraint fk_iam_role_field_policy_resource foreign key (field_resource_key) references iam_permission_resource(resource_key) on delete cascade
);

create unique index if not exists uk_iam_role_field_policy on iam_role_field_policy(role_id, field_resource_key);

create table if not exists iam_role_data_scope_rule (
  id bigint primary key,
  role_id bigint not null,
  scope_resource_key varchar(128) not null,
  scope_type varchar(32) not null,
  scope_value varchar(512) not null,
  created_at timestamptz not null default now(),
  constraint fk_iam_role_data_scope_rule_role foreign key (role_id) references iam_role(id) on delete cascade,
  constraint fk_iam_role_data_scope_rule_resource foreign key (scope_resource_key) references iam_permission_resource(resource_key) on delete cascade
);

create unique index if not exists uk_iam_role_data_scope_rule on iam_role_data_scope_rule(role_id, scope_resource_key, scope_type);

create table if not exists iam_login_session (
  session_id varchar(64) primary key,
  user_id bigint not null,
  org_id bigint not null,
  status varchar(32) not null,
  issued_at timestamptz not null,
  last_seen_at timestamptz not null default now(),
  absolute_expire_at timestamptz not null,
  logout_at timestamptz,
  client_ip_hash varchar(128),
  user_agent_hash varchar(128),
  trace_id varchar(64) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint fk_iam_login_session_user foreign key (user_id) references iam_user(id),
  constraint fk_iam_login_session_org foreign key (org_id) references org_company(id),
  constraint ck_iam_login_session_status check (status in ('ACTIVE', 'LOGGED_OUT', 'EXPIRED', 'REVOKED'))
);

create index if not exists idx_iam_login_session_user_status on iam_login_session(user_id, status);
create index if not exists idx_iam_login_session_org_status on iam_login_session(org_id, status);
create index if not exists idx_iam_login_session_last_seen_at on iam_login_session(last_seen_at);
