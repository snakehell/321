alter table if exists plan_batches
    add column if not exists transportation_order_id uuid;

alter table plan_batches
    add constraint plan_batches_transportation_order_id_fk
        foreign key (transportation_order_id) references transportation_orders (id);

alter table if exists plan_batches_aud
    add column if not exists transportation_order_id uuid;
