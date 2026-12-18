-- A table for storing the user credentials
create table user_credentials(
  user_id uuid primary key references users(id) on delete cascade,
  password_hash varchar(255) not null,
  password_changed_at timestamptz not null default now(),
  
  -- security measurement to stop brute force password guessing
  failed_login_count integer not null default 0,
  locked_until timestamptz 
);

-- A separate table that stores the verification code that we will give to the user
-- while verifying
create table verification_codes(
  id uuid primary key,
  user_id uuid not null references users(id) on delete cascade,
  purpose varchar(32) not null check(
    purpose in (
      'SIGN_UP',
      'PASSWORD_RESET',
      'EMAIL_CHANGE'
    )
  ),
  code_hash char(64) not null,
  expires_at timestamptz not null,
  attempt_count  smallint     NOT NULL DEFAULT 0,
  max_attempts   smallint     NOT NULL DEFAULT 5,
  used_at        timestamptz,
  
  -- this field will be set with the time when a newer code is sent
  revoked_at     timestamptz,                   
  created_at     timestamptz  NOT NULL DEFAULT now()
);

-- To enforce there could be at most one live code per purpose
-- we need a constraints (using index)
create unique index unique_verification_code_live
  on verification_codes(user_id,purpose)
  where used_at is null and revoked_at is null;


-- A table for storing the refresh token
create table refresh_tokens(
  id uuid primary key,
  user_id uuid not null references users(id) on delete cascade,
  family_id uuid not null,
  token_hash char(64) not null unique,
  issued_at timestamptz not null default now(),
  expires_at timestamptz not null,
  revoked_at timestamptz,
  replaced_by_id uuid references refresh_tokens(id),
  user_agent varchar(512),
  ip_address inet
);

CREATE INDEX index_refresh_user_active ON refresh_tokens (user_id) WHERE revoked_at IS NULL;
CREATE INDEX index_refresh_family      ON refresh_tokens (family_id);