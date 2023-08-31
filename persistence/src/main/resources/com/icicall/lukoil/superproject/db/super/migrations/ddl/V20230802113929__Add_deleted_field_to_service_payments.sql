alter table if exists service_payments
    add column if not exists deleted boolean not null default false;

alter table if exists service_payments_aud
    add column if not exists deleted boolean;
