drop view if exists v_zp_data;

-- 1. Переименован столбец FAKT в FACT.
-- 2. Скорректировано отображение данных в столбцах HEAD_QUANTITY и FACT на значения полей "Масса нетто на голове, т" и "Масса нетто на хвосте, т", соответственно.
create or replace view v_zp_data as
select act.id                                                        as DAAS_ID,
       act_pos.id                                                    as SH_ID,
       service_provider.code                                         as SERVICE_PROVIDER_CODE,
       service_provider.name                                         as SERVICE_PROVIDER_NAME,
       service.code                                                  as SERVICE_CODE,
       service.name                                                  as SERVICE_NAME,
       transportation_data.tariff_rate                               as TARIF_VALUE,
       curr.code                                                     as CURRENCY_CODE,
       curr.name                                                     as CURRENCY_NAME,
       sd.payment_assignment_number                                  as PAYMENT_ASSIGNMENT_NUMBER,
       transportation_data.stage_sequence                            as STAGE_SEQUENCE,
       route.name                                                    as ROUTE_NAME,
       transportation_data.total_sum                                 as BY_TARIF,
       transportation_data.head_value                                as HEAD_QUANTITY,
       transportation_data.tail_value                                as FACT,
       case when t_order.compound_type is not null then 1 else 0 end as ISMPCOMPOUND
from transshipment_acts act
         join transshipment_act_positions act_pos on act_pos.act_id = act.id
         join transshipment_act_types act_type on act_type.id = act.transshipment_act_type_id
         join plan_batches pb on act_pos.plan_batch_id = pb.id
         join business_operations bo on bo.id = pb.business_operation_id
         join shipping_documents sd on sd.id = pb.shipping_document_id
         left join transportation_orders t_order on t_order.id = pb.transportation_order_id
         left join routes route on route.id = sd.route_id
         left join lateral (
                select os.service_provider_id,
                       row_number() over (order by os.provider_serial_number, os.service_serial_number,
                           case when sp.related_service_payment_id is null then 0 else 1 end, mtr.name, st.name) as stage_sequence,
                       sp.service_id,
                       sp.currency_id,
                       sp.total_sum,
                       first_value(os.quantity_in) over shippingDocumentValuesGroup::numeric(16, 3) as head_value,
                       last_value(os.quantity_out) over shippingDocumentValuesGroup::numeric(16, 3) as tail_value,
                       sp.tariff_rate
                from order_services os
                         join service_payments sp on sp.order_service_id = os.id
                         join material_technical_resources mtr on sp.service_id = mtr.id
                         join service_types st on os.service_type_id = st.id
                where os.shipping_document_id = sd.id
                  and not sp.deleted
                window shippingDocumentValuesGroup as (
                        partition by os.shipping_document_id
                        order by
                            os.provider_serial_number,
                            os.service_serial_number
                        range between unbounded preceding and unbounded following
                        )
                ) transportation_data on true
         left join counterparties service_provider on service_provider.id = transportation_data.service_provider_id
         left join material_technical_resources service on service.id = transportation_data.service_id
         left join currencies curr on curr.id = transportation_data.currency_id
where pb.cargo_type = 'OIL'
  and not pb.deleted
  and bo.transportable
  and not act_type.outside
  and not act_pos.deleted;

comment on view v_zp_data is 'Данные из заданий на платеж ТН';
comment on column v_zp_data.DAAS_ID is 'ID акта';
comment on column v_zp_data.SH_ID is 'ID позиции акта';
comment on column v_zp_data.SERVICE_PROVIDER_CODE is 'КССС-код Кредитора';
comment on column v_zp_data.SERVICE_PROVIDER_NAME is 'Название Кредитора';
comment on column v_zp_data.SERVICE_CODE is 'КССС-код Услуги';
comment on column v_zp_data.SERVICE_NAME is 'Название Услуги';
comment on column v_zp_data.TARIF_VALUE is 'Тариф на тонну/км для УМН';
comment on column v_zp_data.CURRENCY_CODE is 'КССС-код Валюты';
comment on column v_zp_data.CURRENCY_NAME is 'Название Валюты';
comment on column v_zp_data.PAYMENT_ASSIGNMENT_NUMBER is 'Номер задания на платеж';
comment on column v_zp_data.STAGE_SEQUENCE is 'Порядковый номер услуги в задании на платеж';
comment on column v_zp_data.ROUTE_NAME is 'Наименование маршрута';
comment on column v_zp_data.BY_TARIF is 'Сумма по тарифу для УМН';
comment on column v_zp_data.HEAD_QUANTITY is 'Приём на УМН';
comment on column v_zp_data.FACT is 'Сдача на УМН';
comment on column v_zp_data.ISMPCOMPOUND is 'Признак компаундирования';

grant select on v_zp_data to alpha;
