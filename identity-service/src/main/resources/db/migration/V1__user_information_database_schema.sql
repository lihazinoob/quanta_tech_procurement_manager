-- A role table so that later based on business decision we can modify the roles
create table roles(
  -- primary key of the relation
  id smallint primary key,
  -- alias string name like 'BUYER', 'SELLER', 'ADMIN'
  code varchar(32) not null unique,
  -- a flag (true or false) that checks at the database level about which role can be created by a user itself
  -- for the ADMIN role, it should be false and be checked at the backend logic level also
  self_assignable boolean not null default false
); 

-- populate the roles tables
insert into roles(id,code,self_assignable) values 
  (1, 'BUYER', true),
  (2, 'SELLER', true),
  (3, 'ADMIN', false);

-- only user information related table, dont store the secrets here
create table users(
  id uuid primary key,
  email varchar(320) not null,
  full_name varchar(150) not null,
  status varchar(32) not null default 'PENDING_VERIFICATION',
  email_verified_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  -- a flag that will be used for locking the update (using optimistic locking)
  version bigint not null default 0,

  -- create constraints
  constraint unique_users_email unique(email),
  constraint check_user_status check (
      status in ('PENDING_VERIFICATION','PENDING_PASSWORD','ACTIVE','SUSPENDED','DEACTIVATED')
    )
);

-- a separate relation for storing the role of the enrolled user
create table user_roles(
  user_id uuid not null references users(id) on delete cascade,
  role_id smallint not null references roles(id),
  granted_at timestamptz not null default now(),
  primary key(user_id, role_id)
);




