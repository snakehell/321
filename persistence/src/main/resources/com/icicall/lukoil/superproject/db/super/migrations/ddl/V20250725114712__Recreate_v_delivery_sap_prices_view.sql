-- Отображение наименований Производителя (OIL_PRODUCER) и Покупателя (BUYER_NAME) на дату отгрузки (BL_DATE)
create or replace view v_delivery_sap_prices as
select date_trunc('month', ta.date)::date   as DELIVERY_PERIOD,
       ta.id                                as SHIPMENTDOC_ID,
       tap.id                               as SHIPMENTCARD_ID,
       ed.external_code                     as DIRECTION_ID,
       sp.name                              as DIRECTION,
       ta.date                              as BL_DATE,
       sc.full_number                       as CONTRACT_NUM,
       pc.full_number                       as DK_NUM,
       tap.value                            as NET,
       tapa.value                           as BBL,
       null::varchar                        as BBL_FACTOR,
       producer.code                        as OIL_PRODUCER_ID,
       producer.name                        as OIL_PRODUCER,
       customer.code                        as BUYER_ID,
       customer.name                        as BUYER_NAME,
       pb.external_code                     as PLAN_BATCH_CODE,
       tapc.value                           as SHIPMENTCARD_CODE
from transshipment_acts ta
         join transshipment_act_types tat
                   on ta.transshipment_act_type_id = tat.id
         join transshipment_act_positions tap
                   on ta.id = tap.act_id
         join plan_batches pb
                   on tap.plan_batch_id = pb.id
         join business_operations bo
                   on pb.business_operation_id = bo.id
         left join transshipment_act_position_codes tapc
                   on tap.id = tapc.position_id
                       and tapc.type = 'EXTERNAL'
         left join sales_places sp
                   on pb.sales_place_id = sp.id
         left join enlarged_directions ed
                   on sp.enlarged_direction_id = ed.id
         left join contracts sc
                   on pb.sales_contract_id = sc.id
         left join contracts pc
                   on pb.purchase_contract_id = pc.id
         left join transshipment_act_position_amounts tapa
                   on tapa.position_id = tap.id
                       and tapa.uom_id = (select u.id
                                          from uoms u
                                          where u.code = '267')
         left join lateral get_counterparty_data(pb.producer_id, ta.date) producer on true
         left join lateral get_counterparty_data(pb.customer_id, ta.date) customer on true
where bo.plan_batch_type in ('COMMISSION_OIL_WITHOUT_TRANSPORTATION', 'COMMISSION_OIL_WITH_TRANSPORTATION')
  and not pb.deleted
  and not tap.deleted
  and not (exists (
    select 1
    from transshipment_act_positions
             join transshipment_acts as acts
                  on transshipment_act_positions.act_id = acts.id
             join transshipment_act_types
                  on acts.transshipment_act_type_id = transshipment_act_types.id
    where (
                      ta.id = transshipment_act_positions.previous_act_id
                  and not transshipment_act_types.outside
                  and not transshipment_act_positions.deleted
              )))
  and tat.action_type <> 'COMMISSION_ACCEPTANCE'
  and not tat.outside;

comment on view v_delivery_sap_prices is 'Для отчета о сравнении рыночных и фактических цен';
comment on column v_delivery_sap_prices.DELIVERY_PERIOD is 'Период поставки';
comment on column v_delivery_sap_prices.SHIPMENTDOC_ID is 'ID акта';
comment on column v_delivery_sap_prices.SHIPMENTCARD_ID is 'ID позиции акта';
comment on column v_delivery_sap_prices.DIRECTION_ID is 'ID укрупненного направления поставки';
comment on column v_delivery_sap_prices.DIRECTION is 'Направление поставки';
comment on column v_delivery_sap_prices.BL_DATE is 'Дата отгрузки';
comment on column v_delivery_sap_prices.CONTRACT_NUM is 'Номер контракта на продажу';
comment on column v_delivery_sap_prices.DK_NUM is 'Номер договора комиссии';
comment on column v_delivery_sap_prices.NET is 'Масса нетто, т';
comment on column v_delivery_sap_prices.BBL is 'Объем, баррели';
comment on column v_delivery_sap_prices.BBL_FACTOR is 'Коэффициент пересчета тонн в баррели';
comment on column v_delivery_sap_prices.OIL_PRODUCER_ID is 'Производитель (КССС-код)';
comment on column v_delivery_sap_prices.OIL_PRODUCER is 'Производитель (название)';
comment on column v_delivery_sap_prices.BUYER_ID is 'Покупатель (КССС-код)';
comment on column v_delivery_sap_prices.BUYER_NAME is 'Покупатель (название)';
comment on column v_delivery_sap_prices.PLAN_BATCH_CODE is 'Код номинации';
comment on column v_delivery_sap_prices.SHIPMENTCARD_CODE is 'Код квитанции';

grant select on v_delivery_sap_prices to alpha, powerbi;
