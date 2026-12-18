create table auth_events(
  id bigint generated always as identity primary key,
  user_id uuid references users(id) on delete set null,
  email varchar(320),
  event_type  varchar(40)  NOT NULL,               -- SIGNUP_STARTED, OTP_VERIFIED, LOGIN_FAILED, ...
  success     boolean      NOT NULL,
  ip_address  inet,
  user_agent  varchar(512),
  created_at  timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX index_auth_events_user_time ON auth_events (user_id, created_at DESC);
