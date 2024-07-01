alter table if exists tariff_sections
    alter column length set default 1,
    alter column length set not null;
