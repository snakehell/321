 alter table if exists tankers
    add column if not exists tanker_type_id                uuid,
    add column if not exists tanker_sub_type_id            uuid,
    add column if not exists tanker_sub_sub_type_id        uuid;

alter table tankers
    add constraint tankers_tanker_type_id_fk foreign key (tanker_type_id) references tanker_types (id),
    add constraint tankers_tanker_sub_type_id_fk foreign key (tanker_sub_type_id) references tanker_sub_types (id),
    add constraint tankers_tanker_sub_sub_type_id_fk foreign key (tanker_sub_sub_type_id) references tanker_sub_sub_types (id);

alter table if exists tankers_aud
    add column if not exists tanker_type_id                uuid,
    add column if not exists tanker_sub_type_id            uuid,
    add column if not exists tanker_sub_sub_type_id        uuid;
