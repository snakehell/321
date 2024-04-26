alter table if exists enlarged_directions
    add column if not exists external_code integer;

alter table if exists enlarged_directions_aud
    add column if not exists external_code integer;
