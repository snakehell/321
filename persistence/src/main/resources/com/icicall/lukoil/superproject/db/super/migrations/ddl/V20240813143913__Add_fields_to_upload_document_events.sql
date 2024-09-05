alter table if exists upload_document_events
    add column if not exists occurrence_timestamp timestamp,
    add column if not exists source_host varchar;
