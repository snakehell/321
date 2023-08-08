alter table if exists transportation_orders
    add column if not exists destination_country_id uuid;

alter table transportation_orders
    add constraint transportation_orders_destination_country_id_fk foreign key (destination_country_id) references countries (id);

alter table if exists transportation_orders_aud
    add column if not exists destination_country_id uuid;
