-- Control-plane schema: the only table in the master database.
create table tenant (
    id            varchar(30)  primary key,
    display_name  varchar(100) not null,
    database_name varchar(63)  not null unique,
    status        varchar(20)  not null,
    created_at    timestamptz  not null
);
