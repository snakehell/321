alter table if exists transshipment_act_positions
    alter column value set not null,
    alter column uom_id set not null;
