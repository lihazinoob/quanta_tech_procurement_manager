create table processed_events(
  event_id uuid primary key,
  event_type varchar(64) not null,
  processed_at timestamptz not null default now()
);