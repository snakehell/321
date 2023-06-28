alter table if exists plan_batches
    add column if not exists ccd_id uuid,
    add column if not exists ccd_registration_term date;

alter table plan_batches
    add constraint plan_batches_ccd_id_fk
        foreign key (ccd_id) references custom_cargo_declarations (id);

alter table if exists plan_batches_aud
    add column if not exists ccd_id uuid,
    add column if not exists ccd_registration_term date;
