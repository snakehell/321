alter table if exists tn_route_telegram_documents
    add column if not exists document_text varchar;
