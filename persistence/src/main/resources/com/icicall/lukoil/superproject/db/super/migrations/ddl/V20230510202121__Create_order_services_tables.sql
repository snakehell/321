create table if not exists order_services (
    id                      uuid    not null,
    transportation_order_id uuid    not null,
    shipping_period         date,
    service_provider_id     uuid    not null,
    service_type_id         uuid    not null,
    provider_serial_number  integer not null,
    service_serial_number   integer not null,
    quantity_in             numeric(16, 3)  not null,
    quantity_out            numeric(16, 3)  not null,
    losses                  numeric(16, 3),
    losses_rate             numeric(16, 4),

    constraint order_services_pk primary key (id),
    constraint order_services_transportation_order_id_fk
        foreign key (transportation_order_id) references transportation_orders (id),
    constraint order_services_service_provider_id_fk
        foreign key (service_provider_id) references counterparties (id),
    constraint order_services_service_type_id_fk
        foreign key (service_type_id) references service_types (id)
);

create table if not exists order_services_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    transportation_order_id uuid,
    shipping_period         date,
    service_provider_id     uuid,
    service_type_id         uuid,
    provider_serial_number  integer,
    service_serial_number   integer,
    quantity_in             numeric(16, 3),
    quantity_out            numeric(16, 3),
    losses                  numeric(16, 3),
    losses_rate             numeric(16, 4),

    constraint order_services_aud_pk primary key (id, rev),
    constraint order_services_rev_fk foreign key (rev) references custom_revinfo(id)
);
