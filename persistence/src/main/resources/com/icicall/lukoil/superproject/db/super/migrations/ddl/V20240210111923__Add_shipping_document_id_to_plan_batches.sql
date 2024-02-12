alter table if exists plan_batches
    add column if not exists shipping_document_id uuid;

alter table plan_batches
    add constraint plan_batches_shipping_document_id_fk foreign key (shipping_document_id) references shipping_documents (id);

alter table if exists plan_batches_aud
    add column if not exists shipping_document_id uuid;
