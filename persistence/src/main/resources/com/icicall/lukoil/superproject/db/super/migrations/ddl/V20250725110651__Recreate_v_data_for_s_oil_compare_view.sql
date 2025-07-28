-- Отображение наименования Производителя (PRODUCER_NAME) на начало месяца поставки (M_Y)
create or replace view v_data_for_s_oil_compare as
select pb.shipping_period                       as M_Y,
       pb.quantity_net                          as QUANTITY,
       bo.code                                  as BO_CODE,
       ot.name                                  as OIL_TYPE_CODE,
       producer.code                            as PRODUCER_CODE,
       producer.name                            as PRODUCER_NAME,
       ed.external_code                         as GRAND_DISTRICT_ID,
       sp.name                                  as SD_NAME,
       tail_value                               as FACT_QTY,
       sp.code                                  as SD_CODE,
       c.registry_number                        as CONTARCT_REGISTRY_NUMBER
from plan_batches pb
         join business_operations bo on bo.id = pb.business_operation_id
         left join oil_types ot on ot.id = pb.oil_type_id
         left join contracts c on pb.sales_contract_id = c.id
         left join lateral get_counterparty_data(pb.producer_id, pb.shipping_period) producer on true
         left join sales_places sp on sp.id = pb.sales_place_id
         left join enlarged_directions ed on sp.enlarged_direction_id = ed.id
         left join lateral (
            select order_services.quantity_out as tail_value
            from order_services
            where order_services.shipping_document_id = pb.shipping_document_id
            order by provider_serial_number desc, service_serial_number desc
            limit 1 ) as os on true
where pb.cargo_type = 'OIL';

comment on view v_data_for_s_oil_compare is 'Для отчета по связи Альфа-2 и SOIL';
comment on column v_data_for_s_oil_compare.M_Y is 'Месяц поставки';
comment on column v_data_for_s_oil_compare.QUANTITY is 'Масса нетто, т';
comment on column v_data_for_s_oil_compare.BO_CODE is 'Хозяйственная операция (код)';
comment on column v_data_for_s_oil_compare.OIL_TYPE_CODE is 'Груз (Название типа нефти)';
comment on column v_data_for_s_oil_compare.PRODUCER_CODE is 'Производитель (КССС-код)';
comment on column v_data_for_s_oil_compare.PRODUCER_NAME is 'Производитель (Название)';
comment on column v_data_for_s_oil_compare.GRAND_DISTRICT_ID is 'Укрупненное направление (внешний код)';
comment on column v_data_for_s_oil_compare.SD_NAME is 'Район сбыта (название)';
comment on column v_data_for_s_oil_compare.FACT_QTY is 'Масса нетто на хвосте, т';
comment on column v_data_for_s_oil_compare.SD_CODE is 'Район сбыта (КССС-код)';
comment on column v_data_for_s_oil_compare.CONTARCT_REGISTRY_NUMBER is 'Контракт сбытовой/агентский (реестровый номер)';

grant select on v_data_for_s_oil_compare to alpha, powerbi;
