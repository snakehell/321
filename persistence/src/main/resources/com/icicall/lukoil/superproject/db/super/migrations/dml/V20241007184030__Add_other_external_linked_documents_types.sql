insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Инвентарные акты', 'ACIN'
    where not exists(select * from external_linked_document_types where code = 'ACIN');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'ТАП', 'ADPM'
    where not exists(select * from external_linked_document_types where code = 'ADPM');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Распределение затрат, ведомость услуг', 'CSAL'
    where not exists(select * from external_linked_document_types where code = 'CSAL');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Привязка к ГТД', 'CSDC'
    where not exists(select * from external_linked_document_types where code = 'CSDC');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Фрахтовые расходы', 'FRCS'
    where not exists(select * from external_linked_document_types where code = 'FRCS');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Входящий счет', 'INVI'
    where not exists(select * from external_linked_document_types where code = 'INVI');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Исходящий счет/инвойс', 'INVO'
    where not exists(select * from external_linked_document_types where code = 'INVO');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Потери/излишки', 'LSGN'
    where not exists(select * from external_linked_document_types where code = 'LSGN');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Плановая партия', 'PLBT'
    where not exists(select * from external_linked_document_types where code = 'PLBT');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Оплата', 'PMNT'
    where not exists(select * from external_linked_document_types where code = 'PMNT');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Задание на платеж', 'PMOR'
    where not exists(select * from external_linked_document_types where code = 'PMOR');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Перевыставление', 'RESL'
    where not exists(select * from external_linked_document_types where code = 'RESL');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Маршрутное поручение', 'RTOR'
    where not exists(select * from external_linked_document_types where code = 'RTOR');

insert into external_linked_document_types (id, name, code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Списание сырья', 'RWIS'
    where not exists(select * from external_linked_document_types where code = 'RWIS');
