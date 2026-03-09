create table if not exists log_operation (
  id bigserial primary key,
  org_id bigint,
  user_id bigint,
  username varchar(64),
  session_id varchar(64),
  module_code varchar(64) not null,
  action_code varchar(64) not null,
  biz_type varchar(32),
  biz_id bigint,
  result varchar(32) not null,
  reason_code varchar(64),
  client_ip_hash varchar(128),
  user_agent_hash varchar(128),
  trace_id varchar(64),
  cost_ms integer,
  created_at timestamptz not null default now(),
  constraint ck_log_operation_result check (result in ('SUCCESS', 'FAILURE', 'DENIED'))
);

create index if not exists idx_log_operation_biz on log_operation(biz_type, biz_id, created_at desc);
create index if not exists idx_log_operation_trace_id on log_operation(trace_id);
create index if not exists idx_log_operation_action_created_at on log_operation(action_code, created_at desc);

create table if not exists aud_change_log (
  id bigserial primary key,
  org_id bigint not null,
  biz_type varchar(32) not null,
  biz_id bigint not null,
  change_type varchar(32) not null,
  operator_id bigint not null,
  trace_id varchar(64),
  changed_at timestamptz not null default now()
);

create index if not exists idx_aud_change_log_biz on aud_change_log(biz_type, biz_id, changed_at desc);
create index if not exists idx_aud_change_log_trace_id on aud_change_log(trace_id);

create table if not exists aud_change_item (
  id bigserial primary key,
  log_id bigint not null,
  field_key varchar(128) not null,
  old_value text,
  new_value text,
  display_old varchar(500),
  display_new varchar(500),
  constraint fk_aud_change_item_log foreign key (log_id) references aud_change_log(id) on delete cascade
);

create index if not exists idx_aud_change_item_log on aud_change_item(log_id);
