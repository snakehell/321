alter table if exists transshipment_acts
    add column if not exists transshipment_act_type_id uuid;

alter table transshipment_acts
    add constraint transshipment_acts_transshipment_act_type_id_fk
        foreign key (transshipment_act_type_id) references transshipment_act_types (id);

alter table if exists transshipment_acts_aud
    add column if not exists transshipment_act_type_id uuid;
