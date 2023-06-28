alter table if exists transshipment_acts
    alter column value set not null,
    alter column uom_id set not null;
