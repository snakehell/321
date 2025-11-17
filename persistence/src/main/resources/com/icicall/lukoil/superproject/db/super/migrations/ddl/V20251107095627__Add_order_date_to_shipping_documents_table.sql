alter table if exists shipping_documents
    add column if not exists order_date date;

alter table if exists shipping_documents_aud
    add column if not exists order_date date;
