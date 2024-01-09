alter table if exists plan_batches
    add column if not exists seller_id uuid;

alter table plan_batches
    add constraint plan_batches_seller_id_fk foreign key (seller_id) references counterparties (id);

alter table if exists plan_batches_aud
    add column if not exists seller_id uuid;
