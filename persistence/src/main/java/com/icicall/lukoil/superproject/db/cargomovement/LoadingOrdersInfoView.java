package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LoadingOrdersInfoView {
    public static final Field<String> LOADING_ORDERS = field("loading_orders", String.class);
    public static final Field<LocalDate> MIN_LOADING_ORDER_DATE = field("min_loading_order_date", LocalDate.class);
    public static final Field<LocalDate> MAX_LOADING_ORDER_DATE = field("max_loading_order_date", LocalDate.class);

    public static Select<? extends Record> buildLoadingOrdersInfo() {
        return select(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID.as(ID),
                groupConcatDistinct(concat(
                        TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.NUMBER,
                        inline(" от "),
                        field("to_char({0}, 'DD.MM.YYYY')", TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE)))
                        .separator("; ").as(LOADING_ORDERS),
                min(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE).as(MIN_LOADING_ORDER_DATE),
                max(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE).as(MAX_LOADING_ORDER_DATE))
                .from(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS)
                .where(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.TYPE.eq(AdditionalDocumentType.LOADING_ORDER.name()))
                .groupBy(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID);
    }
}
