create or replace view v_linked_daas_weight as
with unique_linked_acts as (
    select distinct
        master_act.id as MASTER_DAAS_ID,
        linked_acts.id as LINKED_ACT_ID,
        case when u.code = '122' then linked_acts.value
            else net.value end as NET_WEIGHT,
        bbl.value as BBL_WEIGHT,
        case when u.code = '2553' then linked_acts.value
            else astm.value end as ASTM_WEIGHT
    from transshipment_acts master_act
    join transshipment_act_positions master_pos
        on master_act.id = master_pos.act_id
    join related_plan_batches rpb
        on master_pos.plan_batch_id = rpb.plan_batch_parent_id
    left join transshipment_act_positions linked_pos
        on linked_pos.plan_batch_id = rpb.plan_batch_child_id
               and linked_pos.deleted is false
    left join transshipment_acts linked_acts
        on linked_pos.act_id = linked_acts.id
               and linked_acts.transshipment_act_type_id not in (select id
                                                                 from transshipment_act_types
                                                                 where action_type = 'COMMISSION_ACCEPTANCE')
               and not exists(select 1
                              from transshipment_act_positions next_positions
                              where next_positions.deleted is false
                                and next_positions.previous_act_id = linked_acts.id)
    left join uoms u
        on linked_acts.uom_id = u.id
    left join transshipment_act_amounts net
        on linked_acts.id = net.transshipment_act_id
               and net.uom_id in (select id from uoms where code = '122')
    left join transshipment_act_amounts bbl
        on linked_acts.id = bbl.transshipment_act_id
               and bbl.uom_id in (select id from uoms where code = '267')
    left join transshipment_act_amounts astm
        on linked_acts.id = astm.transshipment_act_id
               and astm.uom_id in (select id from uoms where code = '2553')
    where master_act.cargo_type = 'OIL'
        and master_pos.deleted is false
)

select
    MASTER_DAAS_ID,
    sum(NET_WEIGHT) as LINKED_NET_WEIGHT,
    sum(BBL_WEIGHT) as LINKED_BBL_WEIGHT,
    sum(ASTM_WEIGHT) as LINKED_ASTM_WEIGHT
from unique_linked_acts
group by MASTER_DAAS_ID;

comment on view v_linked_daas_weight is 'Для отображения данных связанного первичного документа';
comment on column v_linked_daas_weight.MASTER_DAAS_ID is 'ID акта';
comment on column v_linked_daas_weight.LINKED_NET_WEIGHT is 'Сумма Масса нетто ГОСТ, т первичных документов, связанных с дочерними партиями акта';
comment on column v_linked_daas_weight.LINKED_BBL_WEIGHT is 'Сумма Объем, баррель первичных документов, связанных с дочерними партиями акта';
comment on column v_linked_daas_weight.LINKED_ASTM_WEIGHT is 'Сумма Масса нетто, т в тоннах ASTM первичных документов, связанных с дочерними партиями акта';

grant select on v_linked_daas_weight to alpha;
