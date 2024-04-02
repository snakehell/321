alter table if exists loading_instructions
    drop column if exists unload_point_id;

alter table if exists loading_instructions_aud
    drop column if exists unload_point_id;
