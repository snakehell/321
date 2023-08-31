CREATE OR REPLACE VIEW v_oil_vehicles AS
    SELECT ID AS OILVEHICLES_ID,
           NAME_RU AS VNAME,
           NAME AS VNAME_EN,
           IMO AS IMO,
           MMSI AS MMSI
    FROM tankers;
GRANT SELECT ON v_oil_vehicles TO alpha;
