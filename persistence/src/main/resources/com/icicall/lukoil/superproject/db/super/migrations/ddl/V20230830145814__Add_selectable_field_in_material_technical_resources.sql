alter table material_technical_resources
    add column if not exists selectable boolean default false;

alter table material_technical_resources_aud
    add column if not exists selectable boolean;
