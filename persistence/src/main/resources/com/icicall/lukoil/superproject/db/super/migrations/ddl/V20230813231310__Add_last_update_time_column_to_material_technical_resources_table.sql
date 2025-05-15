alter table if exists material_technical_resources
    add column if not exists last_update_time timestamp default current_timestamp;
