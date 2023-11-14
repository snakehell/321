alter table if exists transshipment_act_types
    add column if not exists outside boolean default false;

alter table if exists transshipment_act_types_aud
    add column if not exists outside boolean;
