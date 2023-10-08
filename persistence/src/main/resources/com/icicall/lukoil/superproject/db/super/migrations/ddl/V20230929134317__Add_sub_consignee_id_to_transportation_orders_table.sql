alter table if exists transportation_orders
    add column if not exists sub_consignee_id uuid;

alter table transportation_orders
    add constraint transportation_orders_sub_consignee_id_fk
        foreign key (sub_consignee_id) references counterparties (id);

alter table if exists transportation_orders_aud
    add column if not exists sub_consignee_id uuid;
