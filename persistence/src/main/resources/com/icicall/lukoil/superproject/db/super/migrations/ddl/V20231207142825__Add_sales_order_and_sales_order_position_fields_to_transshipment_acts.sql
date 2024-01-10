alter table if exists transshipment_acts
    add column if not exists sales_order_id uuid;

alter table if exists transshipment_acts
    add constraint transshipment_acts_sales_order_id_fk
        foreign key (sales_order_id) references contracts (id);

alter table if exists transshipment_acts_aud
    add column if not exists sales_order_id uuid;

alter table if exists transshipment_acts
    add column if not exists sales_order_position_id uuid;

alter table if exists transshipment_acts
    add constraint transshipment_acts_sales_order_position_id_fk
        foreign key (sales_order_position_id) references contract_positions (id);

alter table if exists transshipment_acts_aud
    add column if not exists sales_order_position_id uuid;
