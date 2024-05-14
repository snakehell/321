insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       '172854',
       'Услуги транспортировки',
       'Услуги транспортировки',
       'Услуги транспортировки',
       '903010000000000',
       null,
       true,
       current_timestamp
where not exists(select * from material_technical_resources where code = '172854');

insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       '3546092',
       'Прочие услуги',
       'Прочие услуги',
       'Прочие услуги',
       '918000000000000',
       null,
       true,
       current_timestamp
where not exists(select * from material_technical_resources where code = '3546092');
