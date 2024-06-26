insert into business_operations(id, code, name, description, market, plan_batch_type,
                                shipment_condition_id, transportable, destination_point_required)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       '301020',
       'Продажа услуг по организации тр-ки продукции переработки на внутреннем рынке (труба)',
       'Продажа услуг по организации тр-ки продукции переработки на внутреннем рынке (труба)',
       'INTERNAL',
       'AGENT_OIL_PRODUCTS',
       (select sc.id from shipment_conditions sc where code = '6'),
       true,
       true
where not exists(select * from business_operations where code = '301020');


insert into business_operations(id, code, name, description, market, plan_batch_type,
                                shipment_condition_id, transportable, destination_point_required)
select (md5(random()::text || clock_timestamp()::text)::uuid),
       '302040',
       'Продажа услуг по организации тр-ки продукции переработки на экспорт (труба)',
       'Продажа услуг по организации тр-ки продукции переработки на экспорт (труба)',
       'EXPORT',
       'AGENT_OIL_PRODUCTS',
       (select sc.id from shipment_conditions sc where code = '6'),
       true,
       true
where not exists(select * from business_operations where code = '302040');
