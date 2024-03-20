alter table if exists tankerloads
    add column if not exists readiness_status varchar not null default 'DRAFT';

alter table if exists tankerloads_aud
    add column if not exists readiness_status varchar;
