alter table if exists transportation_order_documents
add column if not exists type varchar;

alter table if exists transportation_order_documents_aud
add column if not exists type varchar;
