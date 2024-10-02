insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'TRANSPORTATION', '9565', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'TRANSPORTATION' and l.service_code = '9565' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'TRANSPORTATION', '3651244', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'TRANSPORTATION' and l.service_code = '3651244' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'TRANSPORTATION', '3709226', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'TRANSPORTATION' and l.service_code = '3709226' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'TRANSPORTATION', '9564', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'TRANSPORTATION' and l.service_code = '9564' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'TRANSPORTATION', '9599', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'TRANSPORTATION' and l.service_code = '9599' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'TRANSPORTATION', '103746', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'TRANSPORTATION' and l.service_code = '103746' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'DISPATCHING', '10483', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'DISPATCHING' and l.service_code = '10483' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'DISPATCHING', '3661073', '643'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'DISPATCHING' and l.service_code = '3661073' and l.currency_code = '643');

insert into linked_plan_batches_report_settings(type, service_code, currency_code)
select 'EURO_TRANSPORTATION', '9565', '978'
where not exists(
    select 1 from linked_plan_batches_report_settings l
        where l.type = 'EURO_TRANSPORTATION' and l.service_code = '9565' and l.currency_code = '978');
