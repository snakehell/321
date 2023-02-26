create table if not exists shipment_conditions (
    id              uuid    not null,
    code            varchar not null,
    name            varchar not null,

    constraint shipment_conditions_pk primary key (id),
    constraint shipment_conditions_uq unique (code)
);
