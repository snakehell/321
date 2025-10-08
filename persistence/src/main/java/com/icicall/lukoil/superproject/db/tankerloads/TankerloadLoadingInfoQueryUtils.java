package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.common.KsssCodeConstants;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingDatesSearchCriteria;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Value;
import lombok.experimental.FieldNameConstants;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.data.util.Pair;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.selectOne;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TankerloadLoadingInfoQueryUtils {

    public static Select<? extends Record> buildActsSelection(@NonNull Field<?> field,
                                                              boolean distinct,
                                                              @NonNull Condition condition,
                                                              @NonNull Collection<Pair<Table<?>, Condition>> joins,
                                                              @NonNull LoadingDatesSearchCriteria searchCriteria) {

        var select = (distinct
                ? selectDistinct(field)
                : select(field))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID));

        for (Pair<Table<?>, Condition> join : joins) {
            select = select.leftJoin(join.getFirst()).on(join.getSecond());
        }

        return select.where(condition
                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                .andNot(TANKERLOAD_POSITIONS.DELETED)
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.DISPATCH.name()))
                .and(SHIPMENT_CONDITIONS.CODE.eq(KsssCodeConstants.ShipmentCondition.SEA))
                .and(buildActsSelectionCondition(searchCriteria)));
    }

    private static Condition buildActsSelectionCondition(@NonNull LoadingDatesSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getShipDateSince() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DELIVERY_DATE.ge(searchCriteria.getShipDateSince()));
        }

        if (searchCriteria.getShipDateTill() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DELIVERY_DATE.le(searchCriteria.getShipDateTill()));
        }

        if (searchCriteria.getBillOfLadingDateSince() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getBillOfLadingDateSince()));
        }

        if (searchCriteria.getBillOfLadingDateTill() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getBillOfLadingDateTill()));
        }

        if (searchCriteria.getCharterPartyDateSince() != null
                || searchCriteria.getCharterPartyDateTill() != null) {

            condition = condition.and(exists(selectOne()
                    .from(LOADING_INSTRUCTIONS)
                    .where(LOADING_INSTRUCTIONS.ID.eq(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID)
                            .and(buildCharterPartyDatesCondition(searchCriteria)))));
        }

        return condition;
    }

    public static Condition buildInstructionsCondition(@NonNull LoadingDatesSearchCriteria searchCriteria,
                                                       @NonNull Field<UUID> loadingInstructionId) {

        Condition condition = LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                .and(buildCharterPartyDatesCondition(searchCriteria));

        if (searchCriteria.getShipDateSince() != null
                || searchCriteria.getShipDateTill() != null
                || searchCriteria.getBillOfLadingDateSince() != null
                || searchCriteria.getBillOfLadingDateTill() != null) {

            condition = condition.and(exists(buildActsSelection(inline(1),
                    false,
                    TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId),
                    Collections.emptyList(),
                    searchCriteria)));
        }

        return condition;
    }

    public static Condition buildCharterPartyDatesCondition(@NonNull LoadingDatesSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getCharterPartyDateSince() != null) {
            condition = condition.and(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE
                    .ge(searchCriteria.getCharterPartyDateSince()));
        }

        if (searchCriteria.getCharterPartyDateTill() != null) {
            condition = condition.and(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE
                    .le(searchCriteria.getCharterPartyDateTill()));
        }

        return condition;
    }

    static BigDecimal summarizeVolumeData(Record r,
                                          Field<JSONB[]> transshipmentActsDataField,
                                          Function<ActsData, BigDecimal> mapper) {

        val actsArray = r.get(transshipmentActsDataField, ActsData[].class);

        if (actsArray == null || actsArray.length == 0) {
            return null;
        }

        return Arrays.stream(actsArray)
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    @Value
    @FieldNameConstants
    public static class ActsData {
        String number;
        String date;
        String deliveryDate;
        BigDecimal netVolume;
        BigDecimal grossVolume;
        BigDecimal barrelVolume;

        public LocalDate getDate() {
            return DateUtils.parse(date);
        }

        public LocalDate getDeliveryDate() {
            return DateUtils.parse(deliveryDate);
        }
    }
}
