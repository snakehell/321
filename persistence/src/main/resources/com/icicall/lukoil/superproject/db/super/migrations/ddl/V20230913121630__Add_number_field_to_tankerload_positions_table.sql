alter table if exists tankerload_positions
    add column if not exists bill_of_lading_plan_number integer;

alter table if exists tankerload_positions_aud
    add column if not exists bill_of_lading_plan_number integer;
