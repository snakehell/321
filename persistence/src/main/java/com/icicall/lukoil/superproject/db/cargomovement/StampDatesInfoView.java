package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;

public class StampDatesInfoView {
    public static final Field<LocalDate> MIN_STAMP_DATE = field("min_stamp_date", LocalDate.class);
    public static final Field<LocalDate> MAX_STAMP_DATE = field("max_stamp_date", LocalDate.class);
    public static final Field<String> STAMP_DATES = field("stamp_dates", String.class);

    public static Select<? extends Record> buildStampDatesInfo(Field<UUID> actId) {
        val docs = TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.as("stamp_dates_docs");

        return select(groupConcatDistinct(
                        field("to_char({0}, 'DD.MM.YYYY')", docs.STAMP_DATE)).separator("<br/>").as(STAMP_DATES),
                min(docs.STAMP_DATE).as(MIN_STAMP_DATE),
                max(docs.STAMP_DATE).as(MAX_STAMP_DATE))
                .from(docs)
                .where(docs.TYPE.eq(AdditionalDocumentType.CARGO_MANIFEST_STAMP_DATE.name()))
                .and(docs.ACT_ID.eq(actId));
    }
}
