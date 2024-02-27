alter table if exists tankerloads
    add column if not exists unload_point_id uuid;

alter table if exists tankerloads
    add constraint tankerloads_unload_point_id_fk foreign key (unload_point_id) references unload_points (id);

alter table if exists tankerloads_aud
    add column if not exists unload_point_id uuid;
