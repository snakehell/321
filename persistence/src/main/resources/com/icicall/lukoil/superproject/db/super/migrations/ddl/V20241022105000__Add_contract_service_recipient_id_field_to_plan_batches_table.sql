alter table if exists plan_batches
    add column if not exists contract_service_recipient_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_contract_service_recipient_id_fk foreign key (contract_service_recipient_id) references counterparties (id);

alter table if exists plan_batches_aud
    add column contract_service_recipient_id uuid;
