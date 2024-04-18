alter table if exists plan_batches
    add column if not exists transportation_order_authority_document_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_transportation_order_authority_document_id_fk foreign key (transportation_order_authority_document_id) references authority_documents (id);

alter table if exists plan_batches_aud
    add column if not exists transportation_order_authority_document_id uuid;

alter table if exists plan_batches
    add column if not exists refinery_confirmation_authority_document_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_refinery_confirmation_authority_document_id_fk foreign key (refinery_confirmation_authority_document_id) references authority_documents (id);

alter table if exists plan_batches_aud
    add column if not exists refinery_confirmation_authority_document_id uuid;
