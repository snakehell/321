alter table if exists contracts
    add column if not exists parent_contract_number varchar;

alter table if exists contracts_aud
    add column if not exists parent_contract_number varchar;
