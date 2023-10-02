alter table if exists plan_batches
    add column if not exists cargo_flow_id uuid;

alter table plan_batches
    add constraint plan_batches_cargo_flow_id_fk foreign key (cargo_flow_id) references cargo_flows (id);

alter table if exists plan_batches_aud
    add column if not exists cargo_flow_id uuid;
