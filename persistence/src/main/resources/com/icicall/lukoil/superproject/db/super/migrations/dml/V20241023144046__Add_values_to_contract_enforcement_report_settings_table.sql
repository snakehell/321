with vals (type, value) as (
    values ('OUTSIDE_BILL_OF_LADING_COUNTRY_CODE', '4'),
           ('MISSING_MINENERGO_PORT_DESCRIPTION', 'Иной порт'),
           ('MISSING_MINENERGO_PORT_EXTERNAL_CODE', 'XXXX'))
insert into contract_enforcement_report_settings (type, value)
select v.type, v.value
from vals v
where not exists (
    select 1
    from contract_enforcement_report_settings c
    where c.type = v.type);
