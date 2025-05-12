alter table if exists custom_cargo_declarations
    add column if not exists commission_contract_id uuid;

alter table custom_cargo_declarations
    add constraint custom_cargo_declarations_commission_contract_id_fk foreign key (commission_contract_id) references contracts (id);

alter table if exists custom_cargo_declarations_aud
    add column if not exists commission_contract_id uuid;
