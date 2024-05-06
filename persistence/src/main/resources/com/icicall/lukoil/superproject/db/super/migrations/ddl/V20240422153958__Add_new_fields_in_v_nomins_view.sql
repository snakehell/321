DROP VIEW IF EXISTS v_nomins;

-- Добавлены новые поля NOM_PIER, TANKER_NAME_RUS, PORT_NAME
CREATE OR REPLACE VIEW v_nomins AS
SELECT tload.id                  AS ID,
       tload.shipping_date_since AS NOM_LAYCANMIN,
       tload.shipping_date_till  AS NOM_LAYCANMAX,
       tload.berth               as NOM_PIER,
       tanker_name.name          as TANKER_NAME_RUS,
       rn.name                   AS PORT_NAME
FROM tankerloads tload
         JOIN route_nodes rn on rn.id = tload.departure_point_id
         LEFT JOIN LATERAL (
            SELECT tn.name
            FROM tanker_names tn
            WHERE tn.tanker_id = tload.tanker_id
            ORDER BY tn.since_date DESC
            LIMIT 1
    ) AS tanker_name on true
WHERE tload.cargo_type = 'OIL';

COMMENT ON VIEW v_nomins IS 'Танкерные номинации';
COMMENT ON COLUMN v_nomins.ID IS 'ID танкерной номинации';
COMMENT ON COLUMN v_nomins.NOM_LAYCANMIN IS 'Дата погрузки, с';
COMMENT ON COLUMN v_nomins.NOM_LAYCANMAX IS 'Дата погрузки, по';
COMMENT ON COLUMN v_nomins.NOM_PIER IS 'Номер причала';
COMMENT ON COLUMN v_nomins.TANKER_NAME_RUS IS 'Актуальное наименование танкера на русском';
COMMENT ON COLUMN v_nomins.PORT_NAME IS 'Название порта';

GRANT SELECT ON v_nomins TO alpha;
