create or replace view v_ecm_ships_data as
select pb.shipping_period                                           as M_Y,
       sp.code                                                      as DELIVERY_PLACE_CODE,
       sp.name                                                      as DELIVERY_PLACE,
       producer.code                                                as PRODUCER_CODE,
       producer.name                                                as PRODUCER_NAME,
       buyer.code                                                   as BUYER_CODE,
       buyer.name                                                   as BUYER_NAME,
       case when pb.market = 'EXPORT' then 1 else 0 end             as IS_EXPORT,
       pb.quantity_net                                              as PLAN_QTY,
       coalesce(acts.delivery_date, acts.date)::date  				as SHIP_DATE,
       gross.value::numeric(16,3)  									as FACT_GROSS_QTY,
       positions.value::numeric(16,3)                               as FACT_NET_QTY
from plan_batches pb
join business_operations bo
    on bo.id = pb.business_operation_id
left join sales_places sp
    on pb.sales_place_id = sp.id
left join counterparties producer
    on pb.producer_id = producer.id
left join contracts sales_contract
    on sales_contract.id = pb.sales_contract_id
left join counterparties buyer
    on buyer.id = sales_contract.customer_id
left join transshipment_act_positions positions
    on bo.plan_batch_type <> 'PURCHASING_BATCH'
        and pb.id = positions.plan_batch_id
        and not positions.deleted
left join transshipment_acts acts
    on acts.id = positions.act_id
left join transshipment_act_types act_type
    on act_type.id = acts.transshipment_act_type_id
left join transshipment_act_amounts gross
          on (gross.transshipment_act_id = acts.id
              and gross.uom_id = (select id
                                  from uoms
                                  where uoms.code = '388'))
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
    and not pb.deleted
    and act_type.action_type is distinct from 'COMMISSION_ACCEPTANCE'
    and act_type.outside is distinct from true
    and not exists(select 1
                   from transshipment_act_positions next_positions
                        join transshipment_acts next_acts
                            on next_positions.act_id = next_acts.id
                        join transshipment_act_types next_act_type
                            on next_act_type.id = next_acts.transshipment_act_type_id
                   where not next_positions.deleted
                       and not next_act_type.outside
                       and next_positions.previous_act_id = acts.id);

comment on view v_ecm_ships_data is 'Для передачи данных в ЕЦМ';
comment on column v_ecm_ships_data.M_Y is 'Период плановой партии';
comment on column v_ecm_ships_data.DELIVERY_PLACE_CODE is 'КССС-код района сбыта';
comment on column v_ecm_ships_data.DELIVERY_PLACE is 'Название района сбыта';
comment on column v_ecm_ships_data.PRODUCER_CODE is 'КССС-код производителя нефти';
comment on column v_ecm_ships_data.PRODUCER_NAME is 'Название производителя нефти';
comment on column v_ecm_ships_data.BUYER_CODE is 'КССС-код покупателя';
comment on column v_ecm_ships_data.BUYER_NAME is 'Название покупателя';
comment on column v_ecm_ships_data.IS_EXPORT is 'Признак экспортной партии';
comment on column v_ecm_ships_data.PLAN_QTY is 'Количество плановой партии';
comment on column v_ecm_ships_data.SHIP_DATE is 'Дата отгрузки';
comment on column v_ecm_ships_data.FACT_GROSS_QTY is 'Вес брутто отгрузки';
comment on column v_ecm_ships_data.FACT_NET_QTY is 'Вес нетто отгрузки';

grant select on v_ecm_ships_data to esb;
