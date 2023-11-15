alter table if exists shipments
    add column if not exists tanker_id integer;

alter table shipments
    add constraint shipments_tanker_id_fk
        foreign key (tanker_id) references tankers (id);

alter table if exists shipments_aud
    add column if not exists tanker_id integer;
