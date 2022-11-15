alter table if exists contracts
    alter column start_date drop not null,
    alter column end_date drop not null;
