alter table if exists transportation_orders
    add column if not exists sales_place_id uuid;

alter table if exists transportation_orders
    add constraint transportation_orders_sales_place_id_fk
        foreign key (sales_place_id) references sales_places (id);

alter table if exists transportation_orders_aud
    add column if not exists sales_place_id uuid;
