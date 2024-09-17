alter table material_technical_resources
    add column if not exists available_for_planning boolean default false;

alter table material_technical_resources_aud
    add column if not exists available_for_planning boolean;
