ALTER VIEW v_processing_consignments_data
    RENAME BO_ID TO S4_PLANBATCH_ID;

COMMENT ON COLUMN v_processing_consignments_data.S4_PLANBATCH_ID IS NULL;
COMMENT ON COLUMN v_processing_consignments_data.S4_PLANBATCH_ID IS 'Код S/4HANA номинации';
