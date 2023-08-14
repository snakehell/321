alter table if exists business_operations
    add column if not exists transportable boolean;

alter table if exists business_operations_aud
    add column if not exists transportable boolean;