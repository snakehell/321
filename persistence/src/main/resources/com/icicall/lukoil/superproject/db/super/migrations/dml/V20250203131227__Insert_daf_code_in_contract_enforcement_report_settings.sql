insert into contract_enforcement_report_settings(type, value)
select 'DAF_CODE', '10'
where not exists(select 1 from contract_enforcement_report_settings WHERE type = 'DAF_CODE');
