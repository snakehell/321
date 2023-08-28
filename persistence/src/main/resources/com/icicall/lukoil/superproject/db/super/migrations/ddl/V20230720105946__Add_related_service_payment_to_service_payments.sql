alter table if exists service_payments
    add column if not exists related_service_payment_id uuid;

alter table if exists service_payments
    add constraint service_payments_related_service_payment_id_fk foreign key (related_service_payment_id) references service_payments (id);

alter table if exists service_payments_aud
    add column if not exists related_service_payment_id uuid;
