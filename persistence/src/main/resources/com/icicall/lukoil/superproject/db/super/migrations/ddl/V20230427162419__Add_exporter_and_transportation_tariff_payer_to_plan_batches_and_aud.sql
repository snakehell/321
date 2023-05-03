alter table if exists plan_batches
    add column if not exists exporter_id uuid,
    add column if not exists transportation_tariff_payer_id uuid;

alter table plan_batches
    add constraint plan_batches_exporter_id_fk foreign key (exporter_id) references counterparties (id),
    add constraint plan_batches_transportation_tariff_payer_id_fk foreign key (transportation_tariff_payer_id) references counterparties (id);

alter table if exists plan_batches_aud
    add column if not exists exporter_id uuid,
    add column if not exists transportation_tariff_payer_id uuid;
