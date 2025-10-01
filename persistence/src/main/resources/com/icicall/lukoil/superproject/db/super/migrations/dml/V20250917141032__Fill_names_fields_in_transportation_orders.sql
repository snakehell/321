with mapping as (select d.dictionary_code, array_agg(d.description) as descriptions
                 from external_encoding_dictionaries d
                 where d.belonging = 'TN' and d.document_type = 'COUNTERPARTY'
                 group by d.dictionary_code
                 having array_length(array_agg(d.description), 1) = 1)
update transportation_orders as tro
    set consignee_name = data.consignee_name,
        sub_consignee_name = data.sub_consignee_name
from (
    select t.id,
           coalesce(cm.descriptions[1], c.name) as consignee_name,
           coalesce(sm.descriptions[1], s.name) as sub_consignee_name
    from transportation_orders t
        left join lateral get_counterparty_data(t.consignee_id, t.creation_date) c on true
        left join mapping cm on cm.dictionary_code = c.code
        left join lateral get_counterparty_data(t.sub_consignee_id, t.creation_date) s on true
        left join mapping sm on sm.dictionary_code = s.code
    where (t.consignee_id is not null and t.consignee_name is null)
       or (t.sub_consignee_id is not null and t.sub_consignee_name is null)
    ) as data
where tro.id = data.id;
