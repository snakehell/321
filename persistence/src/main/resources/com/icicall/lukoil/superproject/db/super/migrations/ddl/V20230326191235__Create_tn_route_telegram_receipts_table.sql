create table if not exists tn_route_telegram_receipts (
    id                          uuid    not null,
    producer                    varchar,
    departure_point             varchar,
    destination_point           varchar,
    route_telegram              varchar,
    receipt_act_number          varchar,
    receipt_act_date            varchar,
    material_technical_resource varchar,
    value                       varchar,
    consignor                   varchar,

    constraint tn_route_telegram_receipts_pk primary key (id)
);
