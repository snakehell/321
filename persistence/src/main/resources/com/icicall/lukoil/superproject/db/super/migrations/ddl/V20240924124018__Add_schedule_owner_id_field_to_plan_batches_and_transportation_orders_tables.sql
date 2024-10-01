alter table if exists plan_batches
    add column if not exists schedule_owner_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_schedule_owner_id_fk foreign key (schedule_owner_id) references counterparties (id);

alter table if exists plan_batches_aud
    add column schedule_owner_id uuid;

alter table if exists transportation_orders
    add column if not exists schedule_owner_id uuid;

alter table if exists transportation_orders
    add constraint transportation_orders_schedule_owner_id_fk foreign key (schedule_owner_id) references counterparties (id);

alter table if exists transportation_orders_aud
    add column schedule_owner_id uuid;
