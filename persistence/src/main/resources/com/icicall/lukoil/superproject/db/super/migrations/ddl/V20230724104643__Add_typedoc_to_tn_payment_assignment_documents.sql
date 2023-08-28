alter table if exists tn_payment_assignment_documents
    add column if not exists TYPEDOC varchar;
