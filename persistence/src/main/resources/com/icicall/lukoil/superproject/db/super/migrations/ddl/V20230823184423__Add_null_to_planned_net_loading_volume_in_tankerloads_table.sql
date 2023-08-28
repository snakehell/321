alter table if exists tankerloads
    alter column planned_net_loading_volume drop not null;

alter table if exists tankerloads
    alter column planned_net_loading_volume_uom_id drop not null;
