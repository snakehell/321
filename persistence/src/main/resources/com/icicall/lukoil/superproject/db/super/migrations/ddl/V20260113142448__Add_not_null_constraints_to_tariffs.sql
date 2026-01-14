alter table if exists tariffs
    alter column start_date set not null,
    alter column service_type_id set not null,
    alter column price set not null,
    alter column unit set not null,
    alter column currency_id set not null;
