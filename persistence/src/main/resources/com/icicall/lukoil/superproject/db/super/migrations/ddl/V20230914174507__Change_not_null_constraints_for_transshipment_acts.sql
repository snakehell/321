alter table if exists transshipment_acts
    alter column operation drop not null,
    alter column transshipment_act_type_id set not null;
