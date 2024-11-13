package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;

public class LoadingOrdersInfoView {
    public static final Field<String> LOADING_ORDERS = field("loading_orders", String.class);
    public static final Field<LocalDate> MIN_LOADING_ORDER_DATE = field("min_loading_order_date", LocalDate.class);
    public static final Field<LocalDate> MAX_LOADING_ORDER_DATE = field("max_loading_order_date", LocalDate.class);

    public static Select<? extends Record> buildLoadingOrdersInfo(Field<UUID> actId) {
        val docs = TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.as("loading_orders_docs");

        return select(groupConcatDistinct(concat(
                        docs.NUMBER,
                        inline(" от "),
                        field("to_char({0}, 'DD.MM.YYYY')", docs.DATE)))
                        .separator("; ").as(LOADING_ORDERS),
                min(docs.DATE).as(MIN_LOADING_ORDER_DATE),
                max(docs.DATE).as(MAX_LOADING_ORDER_DATE))
                .from(docs)
                .where(docs.TYPE.eq(AdditionalDocumentType.LOADING_ORDER.name()))
                .and(docs.ACT_ID.eq(actId));
    }
}
