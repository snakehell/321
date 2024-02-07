alter table if exists tanker_types
add column if not exists cargo_type varchar;
