package com.icicall.lukoil.superproject.db.portshipments;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.cardinality;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.min;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PortShipmentsQueriesUtils {

    static final Field<String> BUYER = field("buyer", String.class);
    static final Field<String> SURVEYOR = field("surveyor", String.class);
    static final Field<String> SURVEYOR_EN = field("surveyor_en", String.class);
    static final Field<String> TANKERLOAD_POSITION_STATUS = field("tankerload_position_status", String.class);
    static final Field<String> GRADE = field("grade", String.class);
    static final Field<String> IDS = field("ids", String.class);
    static final Field<Boolean> HAS_LOADING_INSTRUCTIONS = field("has_loading_instructions", Boolean.class);
    static final Field<String> CHARTER_PARTY_DATES = field("charter_party_dates", String.class);
    static final Field<String> CONTRACT_FULL_NUMBER = field("contract_full_number", String.class);
    static final Field<String> NOTES = field("notes", String.class);
    static final Field<JSON> ACTS_DATA = field("acts_data", JSON.class);
    static final Field<JSON> PLAN_BATCHES_DATA = field("plan_batches_data", JSON.class);
    static final Field<JSON> INSTRUCTIONS_DATA = field("instructions_data", JSON.class);
    static final Field<String> DESTINATIONS = field("destinations", String.class);

    static Select<? extends Record> buildTankerloadPositionsStatusInfo() {
        return select(when(cardinality(arrayAggDistinct(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS))
                        .eq(1),
                min(TANKERLOAD_POSITIONS.TANKERLOAD_POSITION_SHIPMENT_STATUS)).as(TANKERLOAD_POSITION_STATUS))
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED))
                .groupBy(TANKERLOAD_POSITIONS.TANKERLOAD_ID);
    }

    static Condition buildCondition(@NonNull PortShipmentSearchCriteria searchCriteria,
                                    @NonNull Field<LocalDate> loadingDate) {

        Condition condition = TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name())
                .and(TANKERLOADS.DELETED.isFalse())
                .and(buildDateCondition(searchCriteria, loadingDate));

        if (searchCriteria.getPort() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPort().getId()));
        }

        if (searchCriteria.getLoadingStatus() != null) {
            if (searchCriteria.getLoadingStatus().equals(LoadingStatus.AWAITING)) {
                condition = condition.and(loadingDate.isNull());
            } else {
                condition = condition.and(loadingDate.isNotNull());
            }
        }

        if (searchCriteria.getCustomer() != null
                || searchCriteria.getOilType() != null) {

            condition = condition.and(addPositionsCondition(searchCriteria));
        }

        if (StringUtils.hasText(searchCriteria.getTankerFlag())) {
            condition = condition.and(TANKERLOADS.TANKER_FLAG.likeIgnoreCase(
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getTankerFlag())));
        }

        if (searchCriteria.getUnloadPointId() != null) {
            condition = condition.and(addUnloadPointsCondition(searchCriteria.getUnloadPointId()));
        }

        if (searchCriteria.getTankerId() != null) {
            condition = condition.and(TANKERLOADS.TANKER_ID.eq(searchCriteria.getTankerId()));
        }

        if (searchCriteria.getTankerTypeId() != null) {
            condition = condition.and(TANKERS.TANKER_TYPE_ID.eq(searchCriteria.getTankerTypeId()));
        }

        if (searchCriteria.getTankerSubTypeId() != null) {
            condition = condition.and(TANKERS.TANKER_SUB_TYPE_ID.eq(searchCriteria.getTankerSubTypeId()));
        }

        if (searchCriteria.getTankerSubSubTypeId() != null) {
            condition = condition.and(TANKERS.TANKER_SUB_SUB_TYPE_ID.eq(searchCriteria.getTankerSubSubTypeId()));
        }

        List<UUID> surveyorIds = searchCriteria.getSurveyorIds();
        if (!CollectionUtils.isEmpty(surveyorIds)) {
            condition = condition.and(TANKERLOADS.SURVEYOR_ID.in(surveyorIds));
        }

        return condition;
    }

    private static Condition buildDateCondition(@NonNull PortShipmentSearchCriteria searchCriteria,
                                                @NonNull Field<LocalDate> loadingDate) {

        ShippingPeriodType periodType = searchCriteria.getPeriodType();

        LocalDate sincePeriod = null;
        LocalDate tillPeriodLastDay = null;
        LocalDate tillPeriodFirstDay = null;

        if (periodType == ShippingPeriodType.MONTH
                && searchCriteria.getMonth() != null) {

            sincePeriod = searchCriteria.getMonth().atDay(1);
            tillPeriodLastDay = searchCriteria.getMonth().atEndOfMonth();
            tillPeriodFirstDay = sincePeriod;

        } else if (periodType == ShippingPeriodType.PERIOD
                && searchCriteria.getSince() != null
                && searchCriteria.getTill() != null) {

            sincePeriod = searchCriteria.getSince().atDay(1);
            tillPeriodLastDay = searchCriteria.getTill().atEndOfMonth();
            tillPeriodFirstDay = searchCriteria.getTill().atDay(1);
        }

        Condition actualLoadingDataCondition = loadingDate.isNotNull()
                .and(loadingDate.between(sincePeriod, tillPeriodLastDay));

        Condition notTransferringNoActualLoadingDateCondition = loadingDate.isNull()
                .and(TANKERLOADS.TRANSFERRING.isFalse())
                .and(TANKERLOADS.SHIPPING_DATE_SINCE.le(tillPeriodLastDay))
                .and(TANKERLOADS.SHIPPING_DATE_TILL.ge(sincePeriod));

        Condition transferringNoActualLoadingDateCondition = loadingDate.isNull()
                .and(TANKERLOADS.TRANSFERRING.isTrue())
                .and(TANKERLOADS.PLAN_BATCH_SINCE.le(tillPeriodFirstDay))
                .and(TANKERLOADS.PLAN_BATCH_TILL.ge(sincePeriod));

        return actualLoadingDataCondition
                .or(notTransferringNoActualLoadingDateCondition)
                .or(transferringNoActualLoadingDateCondition);
    }

    private static Condition addPositionsCondition(@NonNull PortShipmentSearchCriteria searchCriteria) {
        Condition condition = TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                .andNot(TANKERLOAD_POSITIONS.DELETED);

        var positionsSubquery = selectOne()
                .from(TANKERLOAD_POSITIONS);

        if (searchCriteria.getCustomer() != null || searchCriteria.getOilType() != null) {
            positionsSubquery = positionsSubquery
                    .join(PLAN_BATCHES)
                    .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID));

            if (searchCriteria.getCustomer() != null) {
                condition = condition.and(PLAN_BATCHES.CUSTOMER_ID.eq(searchCriteria.getCustomer().getId()));
            }

            if (searchCriteria.getOilType() != null) {
                condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
            }
        }

        return exists(positionsSubquery.where(condition));
    }

    private static Condition addUnloadPointsCondition(UUID unloadPointId) {
        return exists(selectOne()
                .from(LOADING_INSTRUCTIONS)
                .join(LOADING_INSTRUCTION_UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID))
                .where(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .and(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(unloadPointId))));
    }
}
