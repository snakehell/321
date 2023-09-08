alter table if exists plan_batches
    add column if not exists temporary_custom_declaration_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_temporary_custom_declaration_id_fk foreign key (temporary_custom_declaration_id)
        references custom_cargo_declarations (id);

alter table if exists plan_batches_aud
    add column if not exists temporary_custom_declaration_id uuid;
