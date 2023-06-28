alter table if exists transshipment_acts
    add column if not exists value numeric(16, 3) default 0,
    add column if not exists uom_id uuid;

alter table transshipment_acts
    add constraint transshipment_acts_uom_id_fk foreign key (uom_id) references uoms (id);

alter table if exists transshipment_acts_aud
    add column if not exists value numeric(16, 3),
    add column if not exists uom_id uuid;
