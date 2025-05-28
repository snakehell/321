alter table if exists tankerloads
    add column if not exists shipment_condition_id uuid,
    add column if not exists vetting_inspection_status varchar,
    add column if not exists approach_date date,
    add column if not exists loading_date date;

alter table if exists tankerloads
    add constraint tankerloads_shipment_condition_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id);

alter table if exists tankerloads_aud
    add column if not exists shipment_condition_id uuid,
    add column if not exists vetting_inspection_status varchar,
    add column if not exists approach_date date,
    add column if not exists loading_date date;
