alter table if exists plan_batches
    add column if not exists transportation_contract_id uuid;

alter table plan_batches
    add constraint plan_batches_transportation_contract_id_fk
        foreign key (transportation_contract_id) references contracts (id);

alter table if exists plan_batches_aud
    add column if not exists transportation_contract_id uuid;
