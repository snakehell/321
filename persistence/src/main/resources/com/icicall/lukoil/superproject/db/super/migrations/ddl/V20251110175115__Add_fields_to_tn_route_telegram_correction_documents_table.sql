alter table if exists tn_route_telegram_correction_documents
    add column if not exists route_telegram_number varchar;

alter table if exists tn_route_telegram_correction_documents
    add column if not exists route_telegram_date varchar;
