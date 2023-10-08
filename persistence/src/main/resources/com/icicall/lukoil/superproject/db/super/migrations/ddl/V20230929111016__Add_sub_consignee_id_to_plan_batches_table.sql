alter table if exists plan_batches
    add column if not exists sub_consignee_id uuid;

alter table plan_batches
    add constraint plan_batches_sub_consignee_id_fk
        foreign key (sub_consignee_id) references counterparties (id);

alter table if exists plan_batches_aud
    add column if not exists sub_consignee_id uuid;
