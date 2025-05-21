create table if not exists freight_costs (
    id                      uuid    not null,
    plan_batch_id           integer,
    shipping_document_id    uuid    not null,
    service_payment_id      uuid,
    quantity_in             numeric(16, 3)  not null,
    quantity_out            numeric(16, 3)  not null,
    currency_id             uuid    not null,
    payment_sum             numeric(16, 3),
    tax_sum                 numeric(16, 3),
    tax_rate                numeric(16, 3),
    tariff                  numeric(16, 2),
    head_loss_calculated    boolean not null,
    external_code           varchar,
    deleted                 boolean not null,
    integration_version     timestamp,

    constraint freight_costs_pk primary key (id),
    constraint freight_costs_plan_batch_id_fk
        foreign key (plan_batch_id) references plan_batches (id),
    constraint freight_costs_shipping_document_id_fk
        foreign key (shipping_document_id) references shipping_documents (id),
    constraint freight_costs_service_payment_id_fk
        foreign key (service_payment_id) references service_payments (id),
    constraint freight_costs_currency_id_fk
        foreign key (currency_id) references currencies (id)
);

create table if not exists freight_costs_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    plan_batch_id           integer,
    shipping_document_id    uuid,
    service_payment_id      uuid,
    quantity_in             numeric(16, 3),
    quantity_out            numeric(16, 3),
    currency_id             uuid,
    payment_sum             numeric(16, 3),
    tax_sum                 numeric(16, 3),
    tax_rate                numeric(16, 3),
    tariff                  numeric(16, 2),
    head_loss_calculated    boolean,
    external_code           varchar,
    deleted                 boolean,
    integration_version     timestamp,

    constraint freight_costs_aud_pk primary key (id, rev),
    constraint freight_costs_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
