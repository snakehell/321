insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_SERVICE_PAYMENTS_CONFIG', 'TN_SERVICE_PAYMENTS');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'orderId', 'ORDERID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'period', 'DATEPER'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'routeId', 'SUPPLYID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProviderId', 'AOMNID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProviderOrderNumber', 'AOMNORD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceOrderNumber', 'SERVORD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceId', 'SERVID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'financialServiceId', 'FSERVID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'financialService', 'FINNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'input', 'INPUT'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'output', 'OUTPUT'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'paymentSum', 'TARIFSUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tax', 'TAXSUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'totalSum', 'WHOLESUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffRate', 'TARIFFRATE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffCurrency', 'TARCUR'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'taxRate', 'TAXSERV'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'unitCode', 'TARUNITCOD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceLength', 'SERVLEN'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'calcHead', 'CALCHEAD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'startDate', 'BEGINDATE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'documentTypeId', 'TYPEDOCID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'paymentAssignmentNumber', 'ZPPAYNUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'paymentAssignmentOrderNumber', 'ZPORDNUM'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_SERVICE_PAYMENTS_CONFIG';
