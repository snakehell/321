create or replace view v_ecm_ships_plan_data as
select pb.shipping_period                                           as M_Y,
       sp.code                                                      as DELIVERY_PLACE_CODE,
       sp.name                                                      as DELIVERY_PLACE,
       producer.code                                                as PRODUCER_CODE,
       producer.name                                                as PRODUCER_NAME,
       buyer.code                                                   as BUYER_CODE,
       buyer.name                                                   as BUYER_NAME,
       case when pb.market = 'EXPORT' then 1 else 0 end             as IS_EXPORT,
       pb.quantity_net                                              as PLAN_QTY
from plan_batches pb
    left join sales_places sp
        on pb.sales_place_id = sp.id
    left join counterparties producer
        on pb.producer_id = producer.id
    left join contracts sales_contract
        on sales_contract.id = pb.sales_contract_id
    left join counterparties buyer
        on buyer.id = sales_contract.customer_id
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
    and not pb.deleted;

comment on view v_ecm_ships_plan_data is 'Для передачи плановых данных в ЕЦМ';
comment on column v_ecm_ships_plan_data.M_Y is 'Период плановой партии';
comment on column v_ecm_ships_plan_data.DELIVERY_PLACE_CODE is 'КССС-код района сбыта';
comment on column v_ecm_ships_plan_data.DELIVERY_PLACE is 'Название района сбыта';
comment on column v_ecm_ships_plan_data.PRODUCER_CODE is 'КССС-код производителя нефти';
comment on column v_ecm_ships_plan_data.PRODUCER_NAME is 'Название производителя нефти';
comment on column v_ecm_ships_plan_data.BUYER_CODE is 'КССС-код покупателя';
comment on column v_ecm_ships_plan_data.BUYER_NAME is 'Название покупателя';
comment on column v_ecm_ships_plan_data.IS_EXPORT is 'Признак экспортной партии';
comment on column v_ecm_ships_plan_data.PLAN_QTY is 'Количество плановой партии';

grant select on v_ecm_ships_plan_data to esb;
