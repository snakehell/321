package com.icicall.lukoil.superproject.db.views;

import org.jooq.Field;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.jooq.impl.DSL.field;

public class JooqFields {

    public static final Field<UUID> ID = field("id", UUID.class);
    public static final Field<LocalDate> DATE = field("date", LocalDate.class);
    public static final Field<LocalDate> CREATION_DATE = field("creation_date", LocalDate.class);
    public static final Field<String> NAME = field("name", String.class);
    public static final Field<String> CODE = field("code", String.class);
    public static final Field<String> PARENT_CLASS = field("parent_class", String.class);
    public static final Field<String> CARGO_TYPE = field("cargo_type", String.class);
    public static final Field<String> CARGO_TYPE_MTR_CLASS = field("cargo_type_mtr_class", String.class);
    public static final Field<BigDecimal> VALUE = field("value", BigDecimal.class);
    public static final Field<String> CHILD_DOCUMENTS = field("child_documents", String.class);
    public static final Field<LocalDate> MIN_CHILD_DOCUMENT_DATE = field("min_child_document_date", LocalDate.class);
    public static final Field<LocalDate> MAX_CHILD_DOCUMENT_DATE = field("max_child_document_date", LocalDate.class);
    public static final Field<Integer> COUNT = field("count", Integer.class);
    public static final Field<Boolean> DELETED = field("deleted", Boolean.class);
    public static final Field<UUID> POSITION_ID = field("position_id", UUID.class);
    public static final Field<BigDecimal> MASS_GOST = field("gost_volume", BigDecimal.class);
    public static final Field<BigDecimal> MASS_GROSS = field("gross_volume", BigDecimal.class);
    public static final Field<BigDecimal> BARREL_VOLUME = field("barrel_volume", BigDecimal.class);
    public static final Field<String> TANKER_NAME_ENGLISH = field("tanker_name_english", String.class);
    public static final Field<String> TANKER_NAME_RU = field("tanker_name_ru", String.class);
    public static final Field<String> DESTINATION = field("destination", String.class);
    public static final Field<BigDecimal> GROSS_MASS_IN_TONS = field("GROSS_MASS_IN_TONS", BigDecimal.class);
    public static final Field<BigDecimal> NET_MASS_IN_TONS_BY_GOST =
            field("NET_MASS_IN_TONS_BY_GOST", BigDecimal.class);
    public static final Field<BigDecimal> NET_MASS_IN_TONS = field("NET_MASS_IN_TONS", BigDecimal.class);

}
