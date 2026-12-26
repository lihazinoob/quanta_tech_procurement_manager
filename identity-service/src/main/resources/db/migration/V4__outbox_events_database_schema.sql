

create table outbox_events(
  
  id uuid primary key,
  event_type varchar(64) not null,
  routing_key varchar(128) not null,

  
  payload text,
  status varchar(16) not null default 'PENDING',
  
  
  created_at timestamptz not null default now(),
  expires_at timestamptz not null,
  processed_at timestamptz,

  -- For logging 
  attempt_count integer not null default 0,
  last_error varchar(500),

  constraint check_outbox_status check (
    status in ('PENDING','PUBLISHED','EXPIRED','FAILED')
  )
  

);