create table if not exists iam_role (
  id bigint primary key,
  role_code varchar(64) not null,
  role_name varchar(128) not null,
  status varchar(32) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists iam_permission (
  id bigint primary key,
  perm_code varchar(128) not null,
  perm_type varchar(32) not null,
  resource_key varchar(128) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists iam_user_account (
  id bigint primary key,
  org_code varchar(64) not null,
  username varchar(64) not null,
  display_name varchar(128) not null,
  password_hash varchar(255) not null,
  status varchar(32) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists iam_user_session (
  session_id varchar(64) primary key,
  user_id bigint not null,
  org_code varchar(64) not null,
  issued_at timestamptz not null,
  absolute_expire_at timestamptz not null,
  status varchar(32) not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create unique index if not exists uk_iam_role_code on iam_role(role_code);
create unique index if not exists uk_iam_permission_code on iam_permission(perm_code);
create unique index if not exists uk_iam_user_org_username on iam_user_account(org_code, username);
