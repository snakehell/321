alter table if exists plan_batches
    add column if not exists tankerload_id uuid;

alter table plan_batches
    add constraint plan_batches_tankerload_id_fk foreign key (tankerload_id) references tankerloads (id);

alter table if exists plan_batches_aud
    add column if not exists tankerload_id uuid;
