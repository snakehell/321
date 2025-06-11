alter table if exists transport_hubs
    add column if not exists own_terminal boolean not null default true;

alter table if exists transport_hubs_aud
    add column if not exists own_terminal boolean;

comment on column transport_hubs.own_terminal is 'Признак собственного терминала';
