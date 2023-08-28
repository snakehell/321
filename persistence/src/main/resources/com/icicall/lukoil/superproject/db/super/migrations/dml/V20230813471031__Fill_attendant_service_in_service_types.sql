update service_types set attendant_service_id =
    (select id from material_technical_resources mtr where mtr.code = '9472')
where code = '27';
