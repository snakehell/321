alter table if exists plan_batches
    add column if not exists destination_country_id uuid;

alter table plan_batches
    add constraint plan_batches_destination_country_id_fk foreign key (destination_country_id) references countries (id);

alter table if exists plan_batches_aud
    add column if not exists destination_country_id uuid;
