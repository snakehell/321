alter table if exists shipping_document_texts add column if not exists tariff_changes boolean;

alter table if exists shipping_document_texts_aud add column if not exists tariff_changes boolean;
