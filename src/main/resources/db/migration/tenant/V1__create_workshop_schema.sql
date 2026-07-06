-- Applied to every tenant database (at provisioning time and on app startup).
create table workshop (
    id         uuid         primary key,
    title      varchar(200) not null,
    instructor varchar(100) not null,
    event_date date         not null,
    capacity   int          not null check (capacity > 0)
);

create table booking (
    id             uuid         primary key,
    workshop_id    uuid         not null references workshop (id) on delete cascade,
    attendee_name  varchar(100) not null,
    attendee_email varchar(200) not null,
    created_at     timestamptz  not null
);

create index booking_workshop_idx on booking (workshop_id);
