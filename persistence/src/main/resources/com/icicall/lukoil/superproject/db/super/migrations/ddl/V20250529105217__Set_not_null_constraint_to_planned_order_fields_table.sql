alter table if exists planned_orders
    alter column addressee set not null,
    alter column header set not null,
    alter column consignor_id set not null;
