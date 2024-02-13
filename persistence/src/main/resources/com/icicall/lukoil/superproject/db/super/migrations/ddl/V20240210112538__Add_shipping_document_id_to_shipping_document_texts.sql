alter table if exists shipping_document_texts
    add column if not exists shipping_document_id uuid;

alter table shipping_document_texts
    add constraint shipping_document_texts_shipping_document_id_fk foreign key (shipping_document_id) references shipping_documents (id);

alter table if exists shipping_document_texts_aud
    add column if not exists shipping_document_id uuid;
