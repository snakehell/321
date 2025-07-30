update transportation_orders as tro
    set producer_name = data.producer_name,
        consignor_name = data.consignor_name,
        tariff_payer_name = data.tariff_payer_name,
        exporter_name = data.exporter_name,
        schedule_owner_name = data.schedule_owner_name
from (
    select t.id,
           p.name as producer_name,
           c.name as consignor_name,
           tp.name as tariff_payer_name,
           e.name as exporter_name,
           so.name as schedule_owner_name
    from transportation_orders t
        left join counterparties p on p.id = t.producer_id
        left join counterparties c on c.id = t.consignor_id
        left join counterparties tp on tp.id = t.tariff_payer_id
        left join counterparties e on e.id = t.exporter_id
        left join counterparties so on so.id = t.schedule_owner_id
    ) as data
where tro.id = data.id;
