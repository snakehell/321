package com.icicall.lukoil.superproject.db.views;

import org.jooq.Field;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.jooq.impl.DSL.field;

public class JooqFields {

    public static final Field<UUID> ID = field("id", UUID.class);
    public static final Field<LocalDate> DATE = field("date", LocalDate.class);
    public static final Field<String> DOCUMENT_NUMBER = field("document_number", String.class);
    public static final Field<String> SALES_PLACE = field("sales_place", String.class);
    public static final Field<String> OIL_TYPE = field("oil_type", String.class);
    public static final Field<String> PRODUCER = field("producer", String.class);
    public static final Field<LocalDate> DOCUMENT_DATE = field("document_date", LocalDate.class);
    public static final Field<LocalDate> CREATION_DATE = field("creation_date", LocalDate.class);
    public static final Field<String> NAME = field("name", String.class);
    public static final Field<String> CODE = field("code", String.class);
    public static final Field<String> PARENT_CLASS = field("parent_class", String.class);
    public static final Field<String> CARGO_TYPE = field("cargo_type", String.class);
    public static final Field<String> CARGO_TYPE_MTR_CLASS = field("cargo_type_mtr_class", String.class);
    public static final Field<BigDecimal> VALUE = field("value", BigDecimal.class);
    public static final Field<Integer> COUNT = field("count", Integer.class);
    public static final Field<Boolean> DELETED = field("deleted", Boolean.class);
    public static final Field<UUID> POSITION_ID = field("position_id", UUID.class);
    public static final Field<BigDecimal> MASS_GOST = field("gost_volume", BigDecimal.class);
    public static final Field<BigDecimal> MASS_GROSS = field("gross_volume", BigDecimal.class);
    public static final Field<BigDecimal> BARREL_VOLUME = field("barrel_volume", BigDecimal.class);
    public static final Field<BigDecimal> WATER_MASS_PERCENTAGE =
            field("water_mass_percentage", BigDecimal.class);
    public static final Field<BigDecimal> CHLORINE_SALTS_MASS_PERCENTAGE =
            field("chlorine_salts_mass_percentage", BigDecimal.class);
    public static final Field<BigDecimal> SEDIMENTS_MASS_PERCENTAGE =
            field("sediments_mass_percentage", BigDecimal.class);
    public static final Field<BigDecimal> SULFUR_MASS_PERCENTAGE =
            field("sulfur_mass_percentage", BigDecimal.class);
    public static final Field<BigDecimal> CHLORINE_SALTS_MASS_CONCENTRATION =
            field("chlorine_salts_mass_concentration", BigDecimal.class);
    public static final Field<BigDecimal> OIL_DENSITY_AT_20_DEGREES =
            field("oil_density_at_20_degrees", BigDecimal.class);
    public static final Field<BigDecimal> OIL_DENSITY_AT_15_DEGREES =
            field("oil_density_at_15_degrees", BigDecimal.class);
    public static final Field<String> TANKER_NAME_ENGLISH = field("tanker_name_english", String.class);
    public static final Field<String> TANKER_NAME_RU = field("tanker_name_ru", String.class);
    public static final Field<String> DESTINATION = field("destination", String.class);
    public static final Field<BigDecimal> GROSS_MASS_IN_TONS = field("GROSS_MASS_IN_TONS", BigDecimal.class);
    public static final Field<BigDecimal> NET_MASS_IN_TONS_BY_GOST =
            field("NET_MASS_IN_TONS_BY_GOST", BigDecimal.class);
    public static final Field<BigDecimal> NET_MASS_IN_TONS = field("NET_MASS_IN_TONS", BigDecimal.class);
    public static final Field<String> ROUTE_TELEGRAM_NUMBER = field("route_telegram_number", String.class);
    public static final Field<String> VEHICLE_NUMBER = field("vehicle_number", String.class);
    public static final Field<UUID> ROUTE_NODE_ID = field("route_node_id", UUID.class);
    public static final Field<String> INVENTORY_POSITION_NUMBER = field("inventory_position_number", String.class);
    public static final Field<String> TYPE = field("type", String.class);
    public static final Field<Integer> ROW_NUM = field("row_num", Integer.class);
    public static final Field<Boolean> FOUND_BY_HISTORY_NAME = field("found_by_history_name", Boolean.class);
    public static final Field<Boolean> HAS_EXTERNAL_LINKED_DOCUMENTS
            = field("has_external_linked_documents", Boolean.class);
    public static final Field<String> STATUS = field("status", String.class);
    public static final Field<BigDecimal> DEVIATION_OR_REMAINDER = field("deviation_or_remainder", BigDecimal.class);
}
