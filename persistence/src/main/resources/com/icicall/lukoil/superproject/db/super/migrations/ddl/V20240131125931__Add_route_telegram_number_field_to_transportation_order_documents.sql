alter table if exists transportation_order_documents
    add column if not exists route_telegram_number varchar;

alter table if exists transportation_order_documents_aud
    add column if not exists route_telegram_number varchar;
