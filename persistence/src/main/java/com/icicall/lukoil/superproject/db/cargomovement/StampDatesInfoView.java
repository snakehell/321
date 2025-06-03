package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;

import static com.icicall.lukoil.superproject.db.SeparatePattern.LINE_BREAK;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StampDatesInfoView {
    public static final Field<LocalDate> MIN_STAMP_DATE = field("min_stamp_date", LocalDate.class);
    public static final Field<LocalDate> MAX_STAMP_DATE = field("max_stamp_date", LocalDate.class);
    public static final Field<String> STAMP_DATES = field("stamp_dates", String.class);

    public static Select<? extends Record> buildStampDatesInfo() {
        return select(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID.as(ID),
                groupConcatDistinct(field("to_char({0}, 'DD.MM.YYYY')", TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.STAMP_DATE))
                        .separator(LINE_BREAK.getPattern())
                        .as(STAMP_DATES),
                min(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.STAMP_DATE).as(MIN_STAMP_DATE),
                max(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.STAMP_DATE).as(MAX_STAMP_DATE))
                .from(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS)
                .where(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.TYPE
                        .eq(AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE.name()))
                .groupBy(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID);
    }
}
