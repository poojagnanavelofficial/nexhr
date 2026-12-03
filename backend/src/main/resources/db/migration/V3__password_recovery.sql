create table password_resets (
  token_hash char(64) primary key,
  user_id bigint not null references users(id),
  expires_at timestamptz not null
);
create index idx_password_resets_user on password_resets(user_id);
