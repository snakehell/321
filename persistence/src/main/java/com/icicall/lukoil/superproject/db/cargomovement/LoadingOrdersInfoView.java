package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_ADDITIONAL_DOCS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.jsonbArrayAgg;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LoadingOrdersInfoView {
    public static final Field<JSONB[]> LOADING_ORDERS = field("loading_orders", JSONB[].class);
    public static final Field<LocalDate> MIN_LOADING_ORDER_DATE = field("min_loading_order_date", LocalDate.class);
    public static final Field<LocalDate> MAX_LOADING_ORDER_DATE = field("max_loading_order_date", LocalDate.class);

    public static Select<? extends Record> buildLoadingOrdersInfo() {
        return select(
                TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID.as(ID),
                jsonbArrayAgg(
                        jsonObject(
                                key(LoadingOrdersInfo.Fields.number).value(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.NUMBER),
                                key(LoadingOrdersInfo.Fields.date).value(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE)
                        )
                ).as(LOADING_ORDERS),
                min(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE).as(MIN_LOADING_ORDER_DATE),
                max(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.DATE).as(MAX_LOADING_ORDER_DATE))
                .from(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS)
                .where(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.TYPE.eq(AdditionalDocumentType.LOADING_ORDER.name()))
                .groupBy(TRANSSHIPMENT_ACT_ADDITIONAL_DOCS.ACT_ID);
    }

    public static List<DocumentInfo> collectLoadingOrdersInfo(Record row) {
        LoadingOrdersInfo[] items = row.get(LOADING_ORDERS, LoadingOrdersInfo[].class);

        if (items == null || items.length == 0) {
            return List.of();
        }

        return Arrays.stream(items)
                .distinct()
                .map(item -> new DocumentInfoImpl(item.number(), item.getDate()))
                .collect(Collectors.toList());
    }

    @FieldNameConstants
    private record LoadingOrdersInfo(String number, String date) {
        private LocalDate getDate() {
            return LocalDate.parse(date);
        }
    }
}
