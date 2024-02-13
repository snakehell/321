package com.icicall.lukoil.superproject.db.views;

import org.jooq.Field;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.jooq.impl.DSL.field;

public class JooqFields {

    public static final Field<UUID> ID = field("id", UUID.class);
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
}
