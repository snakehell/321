alter table if exists sales_places
    add column if not exists sub_consignee_id uuid,
    add column if not exists consignee_id uuid;

alter table if exists sales_places
    add constraint sales_places_sub_consignee_id_fk foreign key (sub_consignee_id) references counterparties (id),
    add constraint sales_places_consignee_id_fk foreign key (consignee_id) references counterparties (id);

alter table if exists sales_places_aud
    add column if not exists sub_consignee_id uuid,
    add column if not exists consignee_id uuid;
