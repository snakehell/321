create table if not exists linked_plan_batches_report_settings (
    type              varchar not null,
    service_code      varchar not null,
    currency_code     varchar not null,

    constraint linked_plan_batches_report_settings_pk primary key (type, service_code, currency_code)
);
