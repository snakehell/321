create table if not exists project_settings (
    type    varchar not null,
    name    varchar,
    value   varchar not null,

    constraint project_settings_pk primary key (type, name, value)
);
