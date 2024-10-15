drop view if exists v_linked_daas_weight;

--Скорректирована логика отображения данных.
create or replace view v_linked_daas_weight as
with unique_child_acts as (
    select distinct
        child_act.id as MASTER_DAAS_ID,
        parent_act.id as LINKED_ACT_ID,
        case when u.code = '122' then parent_act.value
             else net.value end as NET_WEIGHT,
        bbl.value as BBL_WEIGHT,
        case when u.code = '2553' then parent_act.value
             else astm.value end as ASTM_WEIGHT
    from transshipment_acts child_act
             join transshipment_act_positions child_pos
                  on child_act.id = child_pos.act_id
                      and not child_pos.deleted
             join related_plan_batches rpb
                  on child_pos.plan_batch_id = rpb.plan_batch_child_id
             join plan_batches child_act_plan_batch
                  on child_pos.plan_batch_id = child_act_plan_batch.id
                      and child_act_plan_batch.business_operation_id in (select id
                                                                          from business_operations
                                                                          where plan_batch_type = 'COMMISSION_OIL_WITHOUT_TRANSPORTATION')
             join plan_batches parent_plan_batch
                  on rpb.plan_batch_parent_id = parent_plan_batch.id
                      and parent_plan_batch.business_operation_id in (select id
                                                                      from business_operations
                                                                      where plan_batch_type = 'AGENT_OIL')
             join transshipment_act_positions parent_pos
                       on parent_pos.plan_batch_id = rpb.plan_batch_parent_id
                           and not parent_pos.deleted
             join transshipment_acts parent_act
                       on parent_pos.act_id = parent_act.id
                           and parent_act.transshipment_act_type_id not in (select id
                                                                            from transshipment_act_types
                                                                            where action_type = 'COMMISSION_ACCEPTANCE'
                                                                               or outside)
                           and not exists(select 1
                                          from transshipment_act_positions next_positions
                                          where not next_positions.deleted
                                            and next_positions.previous_act_id = parent_act.id)
             join uoms u
                       on parent_act.uom_id = u.id
             left join transshipment_act_amounts net
                       on parent_act.id = net.transshipment_act_id
                           and net.uom_id in (select id
                                              from uoms
                                              where code = '122')
             left join transshipment_act_amounts bbl
                       on parent_act.id = bbl.transshipment_act_id
                           and bbl.uom_id in (select id
                                              from uoms
                                              where code = '267')
             left join transshipment_act_amounts astm
                       on parent_act.id = astm.transshipment_act_id
                           and astm.uom_id in (select id
                                               from uoms
                                               where code = '2553')
    where child_act.transshipment_act_type_id not in (select id
                                                       from transshipment_act_types
                                                       where action_type = 'COMMISSION_ACCEPTANCE'
                                                          or outside)
      and not exists(select 1
                     from transshipment_act_positions next_positions
                              join transshipment_acts next_acts
                                   on next_positions.act_id = next_acts.id
                     where not next_positions.deleted
                       and next_positions.previous_act_id = child_act.id
                       and next_acts.transshipment_act_type_id not in (select id
                                                                       from transshipment_act_types
                                                                       where outside))
)

select
    MASTER_DAAS_ID,
    sum(NET_WEIGHT) as LINKED_NET_WEIGHT,
    sum(BBL_WEIGHT) as LINKED_BBL_WEIGHT,
    sum(ASTM_WEIGHT) as LINKED_ASTM_WEIGHT
from unique_child_acts
group by MASTER_DAAS_ID;

comment on view v_linked_daas_weight is 'Для отображения данных связанного первичного документа';
comment on column v_linked_daas_weight.MASTER_DAAS_ID is 'ID акта комиссионной партии, связанной с родительской агентской';
comment on column v_linked_daas_weight.LINKED_NET_WEIGHT is 'Сумма Масса нетто ГОСТ, т первичных документов, связанных с родительской партией акта';
comment on column v_linked_daas_weight.LINKED_BBL_WEIGHT is 'Сумма Объем, баррель первичных документов, связанных с родительской партией акта';
comment on column v_linked_daas_weight.LINKED_ASTM_WEIGHT is 'Сумма Масса нетто, т первичных документов, связанных с родительской партией акта';

grant select on v_linked_daas_weight to alpha;
