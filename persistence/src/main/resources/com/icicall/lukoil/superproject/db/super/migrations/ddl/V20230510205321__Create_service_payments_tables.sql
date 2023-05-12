create table if not exists service_payments (
    id                  uuid    not null,
    order_service_id    uuid    not null,
    service_id          uuid    not null,
    quantity_in         numeric(16, 3)  not null,
    quantity_out        numeric(16, 3)  not null,
    currency_id         uuid    not null,
    payment_sum         numeric(16, 3),
    tax_sum             numeric(16, 3),
    tax_rate            numeric(16, 3),
    total_sum           numeric(16, 3),
    tariff_rate         numeric(16, 4),
    unit                varchar,
    tariff_start_date   date,
    service_length      numeric(16, 3),
    head_loss_calculated    boolean not null,
    document_type_id        integer,
    payment_assignment_order_number integer,

    constraint service_payments_pk primary key (id),
    constraint service_payments_order_service_id_fk
        foreign key (order_service_id) references order_services (id),
    constraint service_payments_service_id_fk
        foreign key (service_id) references material_technical_resources (id),
    constraint service_payments_currency_id_fk
        foreign key (currency_id) references currencies (id)
);

create table if not exists service_payments_aud (
    id                  uuid    not null,
    rev                 integer not null,
    revtype             smallint,
    order_service_id    uuid,
    service_id          uuid,
    quantity_in         numeric(16, 3),
    quantity_out        numeric(16, 3),
    currency_id         uuid,
    payment_sum         numeric(16, 3),
    tax_sum             numeric(16, 3),
    tax_rate            numeric(16, 3),
    total_sum           numeric(16, 3),
    tariff_rate         numeric(16, 4),
    unit                varchar,
    tariff_start_date   date,
    service_length      numeric(16, 3),
    head_loss_calculated    boolean,
    document_type_id        integer,
    payment_assignment_order_number integer,

    constraint service_payments_aud_pk primary key (id, rev),
    constraint service_payments_rev_fk foreign key (rev) references custom_revinfo(id)
);
