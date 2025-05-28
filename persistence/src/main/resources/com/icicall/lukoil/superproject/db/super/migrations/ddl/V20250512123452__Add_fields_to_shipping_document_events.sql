alter table if exists shipping_document_events
    add column if not exists data_flow varchar,
    add column if not exists modified_timestamp timestamp;
