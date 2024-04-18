alter table if exists transportation_orders
    add column if not exists ref_confirmation_signatory_name            varchar,
    add column if not exists tr_order_signatory_name                    varchar,
    add column if not exists ref_confirmation_signatory_middle_name     varchar,
    add column if not exists tr_order_signatory_middle_name             varchar,
    add column if not exists ref_confirmation_signatory_last_name       varchar,
    add column if not exists tr_order_signatory_last_name               varchar,
    add column if not exists tr_order_authority_document_number         varchar,
    add column if not exists ref_confirmation_authority_document_number varchar,
    add column if not exists tr_order_authority_document_date           date,
    add column if not exists ref_confirmation_authority_document_date   date;

alter table if exists transportation_orders_aud
    add column if not exists ref_confirmation_signatory_name            varchar,
    add column if not exists tr_order_signatory_name                    varchar,
    add column if not exists ref_confirmation_signatory_middle_name     varchar,
    add column if not exists tr_order_signatory_middle_name             varchar,
    add column if not exists ref_confirmation_signatory_last_name       varchar,
    add column if not exists tr_order_signatory_last_name               varchar,
    add column if not exists tr_order_authority_document_number         varchar,
    add column if not exists ref_confirmation_authority_document_number varchar,
    add column if not exists tr_order_authority_document_date           date,
    add column if not exists ref_confirmation_authority_document_date   date;
