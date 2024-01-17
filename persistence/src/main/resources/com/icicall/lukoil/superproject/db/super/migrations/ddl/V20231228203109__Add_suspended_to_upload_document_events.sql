alter table if exists upload_document_events add column if not exists suspended boolean not null default false;
