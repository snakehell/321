create table if not exists shipping_documents (
    id                                  uuid    not null,
    plan_batch_id                       integer not null,
    external_code                       varchar,
    order_number                        varchar,
    status_id                           uuid,
    payment_assignment_number           varchar,
    payment_assignment_date             date,
    route_telegram_number               varchar,
    route_telegram_date                 date,
    quantity                            numeric(16, 3),
    head_loss_calculated                boolean,
    route_id                            uuid,
    payment_type_id                     uuid,
    plan_payment_date                   date,
    shipping_period                     date,
    licence                             varchar,
    declaration                         varchar,
    route_telegram_external_code        varchar,
    reconciliation_route_telegram_mass  numeric(16, 3),
    reconciliation_actual_mass          numeric(16, 3),
    closure_quantity                    numeric(16, 3),
    departure_point_id                  uuid,
    destination_point_id                uuid,
    deleted                             boolean not null default false,

    constraint shipping_documents_pk primary key (id),
    constraint shipping_documents_plan_batch_id_fk
        foreign key (plan_batch_id) references plan_batches (id),
    constraint shipping_documents_status_id_fk
        foreign key (status_id) references shipping_document_statuses (id),
    constraint shipping_documents_route_id_fk
        foreign key (route_id) references routes (id),
    constraint shipping_documents_payment_type_id_fk
        foreign key (payment_type_id) references payment_types (id),
    constraint shipping_documents_departure_point_id_fk
        foreign key (departure_point_id) references route_nodes (id),
    constraint shipping_documents_destination_point_id_fk
        foreign key (destination_point_id) references route_nodes (id)
);

create table if not exists shipping_documents_aud (
    id                                  uuid    not null,
    rev                                 integer not null,
    revtype                             smallint,
    plan_batch_id                       integer,
    external_code                       varchar,
    order_number                        varchar,
    status_id                           uuid,
    payment_assignment_number           varchar,
    payment_assignment_date             date,
    route_telegram_number               varchar,
    route_telegram_date                 date,
    quantity                            numeric(16, 3),
    head_loss_calculated                boolean,
    route_id                            uuid,
    payment_type_id                     uuid,
    plan_payment_date                   date,
    shipping_period                     date,
    licence                             varchar,
    declaration                         varchar,
    route_telegram_external_code        varchar,
    reconciliation_route_telegram_mass  numeric(16,3),
    reconciliation_actual_mass          numeric(16,3),
    closure_quantity                    numeric(16, 3),
    departure_point_id                  uuid,
    destination_point_id                uuid,
    deleted                             boolean,

    constraint shipping_documents_aud_pk primary key (id, rev),
    constraint shipping_documents_rev_fk foreign key (rev) references custom_revinfo(id)
);
