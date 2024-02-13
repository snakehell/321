alter table if exists order_services
    add column if not exists shipping_document_id uuid;

alter table order_services
    add constraint order_services_shipping_document_id_fk foreign key (shipping_document_id) references shipping_documents (id);

alter table if exists order_services_aud
    add column if not exists shipping_document_id uuid;
