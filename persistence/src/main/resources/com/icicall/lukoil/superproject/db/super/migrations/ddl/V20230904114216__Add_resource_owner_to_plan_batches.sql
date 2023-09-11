alter table if exists plan_batches
    add column if not exists resource_owner_id uuid;

alter table plan_batches
    add constraint plan_batches_resource_owner_id_fk foreign key (resource_owner_id) references counterparties (id);

alter table if exists plan_batches_aud
    add column if not exists resource_owner_id uuid;
