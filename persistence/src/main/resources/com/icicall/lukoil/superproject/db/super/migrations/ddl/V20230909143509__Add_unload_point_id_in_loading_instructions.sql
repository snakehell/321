alter table if exists loading_instructions
    add column if not exists unload_point_id uuid;

alter table if exists loading_instructions
    add constraint loading_instructions_unload_point_id_fk
        foreign key (unload_point_id) references unload_points (id);

alter table if exists loading_instructions_aud
    add column if not exists unload_point_id uuid;
