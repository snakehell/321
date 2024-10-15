alter table if exists tankerload_positions
    add column if not exists balance boolean not null default false;

alter table if exists tankerload_positions_aud
    add column if not exists balance boolean;
