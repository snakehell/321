CREATE OR REPLACE VIEW v_ships_licence_zone AS
SELECT pb.shipping_period      AS SHIP_PERIOD,
       pb.id                   AS CON_NUMBER,
       sp.name                 AS SD_NAME,
       shipped_amounts.ton_gross    AS GROSS,
       shipped_amounts.ton_netto    AS NET,
       shipped_amounts.ton_astm     AS ASTM,
       licences.names          AS LICENCE_AREA_REG_NUM
FROM plan_batches pb
    JOIN sales_places sp ON sp.id = pb.sales_place_id
    CROSS JOIN LATERAL (
        SELECT string_agg(text(sl.number), ', ') names
        FROM subsoil_licences sl
            JOIN plan_batch_subsoil_tract_volumes pbstv ON pb.id = pbstv.plan_batch_id
        WHERE sl.tract_id = pbstv.subsoil_tract_id
        GROUP BY pb.id
    ) licences
    CROSS JOIN LATERAL (
        SELECT sum(pos.value) AS ton_netto,
               sum(position_amounts.ton_gross) AS ton_gross,
               sum(position_amounts.ton_astm) AS ton_astm
        FROM transshipment_act_positions pos
            JOIN transshipment_acts ta ON pos.act_id = ta.id
            LEFT JOIN(
                SELECT pa.position_id,
                       max(case when u.code = '388' then value end) AS ton_gross,
                       max(case when u.code = '2553' then value end) AS ton_astm
                FROM transshipment_act_position_amounts pa
                    JOIN uoms u on pa.uom_id = u.id
                GROUP BY pa.position_id
            ) position_amounts ON pos.id = position_amounts.position_id
        WHERE pos.plan_batch_id = pb.id AND NOT pos.deleted AND ta.operation = 'RECEIPT'
    ) shipped_amounts
WHERE pb.cargo_type IN ('OIL', 'GAS_CONDENSATE') AND pb.readiness_status = 'COMPLETE' AND NOT pb.deleted;

COMMENT ON VIEW v_ships_licence_zone IS 'Для отчета по лицензионным участкам';
COMMENT ON COLUMN v_ships_licence_zone.SHIP_PERIOD IS 'Месяц поставки';
COMMENT ON COLUMN v_ships_licence_zone.CON_NUMBER IS 'Номер партии';
COMMENT ON COLUMN v_ships_licence_zone.SD_NAME IS 'Направление поставки (название)';
COMMENT ON COLUMN v_ships_licence_zone.GROSS IS 'Объем, брутто';
COMMENT ON COLUMN v_ships_licence_zone.NET IS 'Объем, т';
COMMENT ON COLUMN v_ships_licence_zone.ASTM IS 'Объем ASTM';
COMMENT ON COLUMN v_ships_licence_zone.LICENCE_AREA_REG_NUM IS 'Лицензионный участок (номера лицензий)';
