-- Скорректировано отображение полей OWNER_CODE и OWNER_NAME:
-- раньше тянулись значения покупателя ПП, сейчас контрагента из договора закупки
create or replace view v_processing_consignments_data as
select pb.shipping_period                as M_Y,
       pb.id                             as CON_ID,
       pb.quantity_net                   as CON_QUANTITY,
       pb.external_code                  as S4_PLANBATCH_ID,
       purchase_contract.registry_number as PURCH_CONTRACT_NUM,
       ed.external_code                  as GR_DISTR_ID,
       producer.code                     as PRODUCER_CODE,
       producer.name                     as PRODUCER_NAME,
       customer.code                     as OWNER_CODE,
       customer.name                     as OWNER_NAME,
       sp.name                           as DIRECTION,
       sp.code                           as DIRECTION_CODE,
       material.code                     as MATERIAL_CODE,
       material.name                     as MATERIAL_NAME
from plan_batches pb
         join business_operations bo on bo.id = pb.business_operation_id
         join material_technical_resources material on material.id = pb.material_id
         left join contracts purchase_contract on purchase_contract.id = pb.purchase_contract_id
         left join lateral get_counterparty_data(pb.producer_id, pb.shipping_period) producer on true
         left join lateral get_counterparty_data(purchase_contract.customer_id, pb.shipping_period) customer on true
         left join sales_places sp on sp.id = pb.sales_place_id
         left join enlarged_directions ed on ed.id = sp.enlarged_direction_id
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
  and bo.plan_batch_type = 'PURCHASING_BATCH'
  and pb.readiness_status = 'COMPLETE'
  and not pb.deleted;

comment on view v_processing_consignments_data is 'Данные партий закупки сырья';
comment on column v_processing_consignments_data.M_Y is 'Месяц поставки';
comment on column v_processing_consignments_data.CON_ID is 'ID партии';
comment on column v_processing_consignments_data.CON_QUANTITY is 'Объем, т';
comment on column v_processing_consignments_data.S4_PLANBATCH_ID is 'код S/4HANA номинации';
comment on column v_processing_consignments_data.PURCH_CONTRACT_NUM is 'Реестровый номер Закупочного контракта';
comment on column v_processing_consignments_data.GR_DISTR_ID is 'ID A2 укрупненного направления';
comment on column v_processing_consignments_data.PRODUCER_CODE is 'КССС-код Производителя';
comment on column v_processing_consignments_data.PRODUCER_NAME is 'Наименование Производителя';
comment on column v_processing_consignments_data.OWNER_CODE is 'КССС-код Владельца';
comment on column v_processing_consignments_data.OWNER_NAME is 'Наименование Владельца';
comment on column v_processing_consignments_data.DIRECTION is 'Направление поставки (название)';
comment on column v_processing_consignments_data.DIRECTION_CODE is 'Направление поставки (КССС-код)';
comment on column v_processing_consignments_data.MATERIAL_CODE is 'Груз (КССС-код)';
comment on column v_processing_consignments_data.MATERIAL_NAME is 'Груз (название)';

grant select on v_processing_consignments_data to alpha, powerbi;
