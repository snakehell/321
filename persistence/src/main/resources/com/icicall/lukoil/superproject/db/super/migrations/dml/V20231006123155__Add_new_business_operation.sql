insert into business_operations(id, code, name, description, market, plan_batch_type,
                                shipment_condition_id, transportable, destination_point_required)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '102060',
        'Продажа комиссионной нефти на экспорт по ЖД (без тр-ки, прием на комиссию и реализация на ЖД станции)',
        'Реализация комиссионной нефти на станции Гетмановская по ЖД накладным перед сливом в трубу КТК',
        'EXPORT',
        'COMMISSION_OIL_WITHOUT_TRANSPORTATION',
        (select sc.id from shipment_conditions sc where code = '1'),
        false,
        false
    where not exists(select * from business_operations where code = '102060');
