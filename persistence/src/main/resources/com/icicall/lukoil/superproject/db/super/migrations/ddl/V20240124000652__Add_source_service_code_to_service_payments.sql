alter table if exists service_payments add column if not exists source_service_code varchar;

alter table if exists service_payments_aud add column if not exists source_service_code varchar;
