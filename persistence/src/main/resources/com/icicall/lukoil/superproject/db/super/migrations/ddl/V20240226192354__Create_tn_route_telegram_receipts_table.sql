create table if not exists tn_route_telegram_reconciliations (
    id                      uuid    not null,
    report_date             varchar,
    route_telegram          varchar,
    route_telegram_status   varchar,
    route_telegram_date     varchar,
    allocated_mass          varchar,
    actual_mass             varchar,
    receipt_act_date        varchar,
    remain                  varchar,

    constraint tn_route_telegram_reconciliations_pk primary key (id)
);
