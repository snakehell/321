package com.icicall.lukoil.superproject.db.tankers;

import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;

import static com.icicall.lukoil.superproject.db.tables.TankerNames.TANKER_NAMES;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.select;

public class TankerNamesView {
    public static final Field<String> TANKER_NAME_ENGLISH = field("tanker_name_english", String.class);
    public static final Field<String> TANKER_NAME_RU = field("tanker_name_ru", String.class);

    public static Select<? extends Record> getTankerNameByDate(Field<Integer> tankerId, Field<LocalDate> date) {
        return select(TANKER_NAMES.ENGLISH_NAME.as(TANKER_NAME_ENGLISH),
                TANKER_NAMES.NAME.as(TANKER_NAME_RU))
                .from(TANKER_NAMES)
                .where(TANKER_NAMES.TANKER_ID.eq(tankerId))
                .and(date.ge(TANKER_NAMES.SINCE_DATE)
                        .and(date.le(TANKER_NAMES.TILL_DATE)
                                .or(TANKER_NAMES.TILL_DATE.isNull())));
    }
}
