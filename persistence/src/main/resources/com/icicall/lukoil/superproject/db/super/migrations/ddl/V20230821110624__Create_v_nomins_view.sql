CREATE OR REPLACE VIEW v_nomins AS
SELECT ID                  AS ID,
       SHIPPING_DATE_SINCE AS NOM_LAYCANMIN,
       SHIPPING_DATE_TILL  AS NOM_LAYCANMAX
FROM tankerloads
WHERE cargo_type = 'OIL';

COMMENT ON VIEW v_nomins IS 'Танкерные номинации';
COMMENT ON COLUMN v_nomins.ID IS 'ID танкерной номинации';
COMMENT ON COLUMN v_nomins.NOM_LAYCANMIN IS 'Дата погрузки, с';
COMMENT ON COLUMN v_nomins.NOM_LAYCANMAX IS 'Дата погрузки, по';
