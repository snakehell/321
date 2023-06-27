alter table if exists inventory_positions
    add column if not exists external_code varchar;

alter table if exists inventory_positions_aud
    add column if not exists external_code varchar;
