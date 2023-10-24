alter table if exists tankerload_positions
    add column if not exists sales_contract_id uuid;

alter table if exists tankerload_positions
    add constraint tankerload_positions_sales_contract_id_fk
        foreign key (sales_contract_id) references contracts (id);

alter table if exists tankerload_positions_aud
    add column if not exists sales_contract_id uuid;
