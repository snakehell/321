alter table if exists tankerloads
    alter column planned_gross_loading_volume drop not null;

alter table if exists tankerloads
    alter column planned_gross_loading_volume_uom_id drop not null;
