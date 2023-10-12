alter table if exists tn_payment_assignment_documents
    add column if not exists document_text varchar;
