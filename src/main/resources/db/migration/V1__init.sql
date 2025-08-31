create table if not exists plate_event (
    id bigserial primary key,
    plate varchar(32) not null,
    type varchar(32) not null,
    source varchar(32) not null,
    timestamp timestamptz not null,
    camera_id varchar(64),
    confidence double precision
);

create index if not exists idx_plate_ts on plate_event (plate, timestamp);
create index if not exists idx_ts on plate_event (timestamp);

