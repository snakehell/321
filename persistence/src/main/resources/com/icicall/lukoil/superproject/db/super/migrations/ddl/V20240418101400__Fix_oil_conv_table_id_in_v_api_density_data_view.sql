-- Сменилась передача в поле CALCBBLTBL_ID, теперь передаем oil_conv_table.id вместо oil_conv_table_pos.id
CREATE OR REPLACE VIEW v_api_density_data AS
SELECT act_pos.id                                   AS SH_ID,
       act.id                                       AS DAAS_ID,
       trunc(density20_params.value, 4)             AS DENSITY_20,
       sales_contract.registry_number               AS CONTRACT_REGISTRY_NUMBER,
       sales_contract.code                          AS CONTRACT_CODE,
       oil_conv_table.code                          AS CALCBBLTBL_CODE,
       oil_conv_table.id                            AS CALCBBLTBL_ID,
       oil_conv_table_pos.oil_density_at_degree_api AS CALC_API,
       oil_conv_table.name                          AS CALCTBL_NAME
FROM transshipment_acts act
         JOIN transshipment_act_positions act_pos ON act_pos.act_id = act.id
         JOIN plan_batches pb ON act_pos.plan_batch_id = pb.id
         JOIN contracts sales_contract ON sales_contract.id = pb.sales_contract_id
         LEFT JOIN transshipment_act_volume_weight_recalc_params density20_params
                   ON density20_params.act_id = act.id AND density20_params.code = 'DENSITY_20'
         LEFT JOIN oil_density_mass_conversion_tables oil_conv_table
                   ON oil_conv_table.code = sales_contract.quantity_conversion_table
         LEFT JOIN oil_density_mass_conversion_table_positions oil_conv_table_pos
                   ON oil_conv_table_pos.oil_density_mass_conversion_table_id = oil_conv_table.id AND oil_conv_table_pos.density_20 = density20_params.value
WHERE pb.cargo_type = 'OIL' AND pb.readiness_status = 'COMPLETE';

GRANT SELECT ON v_api_density_data TO alpha;
