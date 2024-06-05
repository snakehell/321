alter table if exists transshipment_acts
    add column if not exists sales_contract_position_id uuid,
    add column if not exists sales_contract_supply_condition_id uuid,
    add column if not exists sales_contract_supply_direction_id uuid;

alter table if exists transshipment_acts
    add constraint transshipment_acts_sales_contract_position_id_fk foreign key (sales_contract_position_id) references contract_positions (id),
    add constraint transshipment_acts_sales_contract_supply_condition_id_fk foreign key (sales_contract_supply_condition_id) references supply_conditions (id),
    add constraint transshipment_acts_sales_contract_supply_direction_id_fk foreign key (sales_contract_supply_direction_id) references supply_directions (id);

alter table if exists transshipment_acts_aud
    add column if not exists sales_contract_position_id uuid,
    add column if not exists sales_contract_supply_condition_id uuid,
    add column if not exists sales_contract_supply_direction_id uuid;
