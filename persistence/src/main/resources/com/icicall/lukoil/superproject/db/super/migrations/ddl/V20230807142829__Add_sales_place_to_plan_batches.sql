alter table if exists plan_batches
    add column if not exists sales_place_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_sales_place_id_fk
        foreign key (sales_place_id) references sales_places (id);

alter table if exists plan_batches_aud
    add column if not exists sales_place_id uuid;
