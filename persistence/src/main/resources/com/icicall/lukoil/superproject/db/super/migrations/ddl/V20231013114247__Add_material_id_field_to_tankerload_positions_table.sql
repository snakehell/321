alter table if exists tankerload_positions
    add column if not exists material_id uuid;

alter table if exists tankerload_positions
    add constraint tankerload_positions_material_id_fk
        foreign key (material_id) references material_technical_resources (id);

alter table if exists tankerload_positions_aud
    add column if not exists material_id uuid;
