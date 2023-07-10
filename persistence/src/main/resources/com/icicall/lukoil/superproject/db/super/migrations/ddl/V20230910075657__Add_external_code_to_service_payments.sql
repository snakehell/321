alter table if exists service_payments
    add column if not exists external_code varchar;

alter table if exists service_payments_aud
    add column if not exists external_code varchar;
