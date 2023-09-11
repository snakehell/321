alter table if exists business_operations
    add column if not exists destination_point_required boolean not null default true;

alter table if exists business_operations_aud
    add column if not exists destination_point_required boolean;
