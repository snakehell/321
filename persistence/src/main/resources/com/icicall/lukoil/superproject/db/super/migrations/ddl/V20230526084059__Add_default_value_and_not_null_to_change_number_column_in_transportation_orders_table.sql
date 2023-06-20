alter table if exists transportation_orders
    alter column change_number set default 0,
    alter column change_number set not null;
