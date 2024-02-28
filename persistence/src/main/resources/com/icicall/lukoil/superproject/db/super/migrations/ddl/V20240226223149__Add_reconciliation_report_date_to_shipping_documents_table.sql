alter table if exists shipping_documents
    add column if not exists reconciliation_report_date date;

alter table if exists shipping_documents_aud
    add column if not exists reconciliation_report_date date;
