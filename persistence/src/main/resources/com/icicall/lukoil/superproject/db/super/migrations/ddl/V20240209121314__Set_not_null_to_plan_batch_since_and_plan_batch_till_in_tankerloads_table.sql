alter table if exists tankerloads
    alter column plan_batch_since set not null,
    alter column plan_batch_till set not null;
