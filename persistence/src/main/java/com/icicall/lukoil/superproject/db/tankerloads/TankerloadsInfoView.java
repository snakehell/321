package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.ShippingPeriodType;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.Tankerloads;
import com.icicall.lukoil.superproject.db.utils.IdentifiedName;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
import org.jooq.Field;
import org.jooq.JSON;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Record1;
import org.jooq.Select;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static org.jooq.impl.DSL.arrayAgg;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.jsonbObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.trunc;
import static org.jooq.impl.DSL.when;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TankerloadsInfoView {

    static final Field<JSONB[]> CARGO_NAMES = field("cargo_names", JSONB[].class);

    static Condition buildCondition(SearchCriteria searchCriteria,
                                    Select<? extends Record> actualLoadingData,
                                    Field<UUID> tankerloadId) {

        Condition condition = noCondition();

        ShippingPeriodType periodType = searchCriteria.getPeriodType();
        Field<LocalDate> loadingDate = trunc(actualLoadingData.field(LOADING_DATE), DatePart.MONTH);

        if (periodType == ShippingPeriodType.MONTH && searchCriteria.getMonth() != null) {
            LocalDate month = searchCriteria.getMonth().atDay(1);

            condition = condition.and((TANKERLOADS.PLAN_BATCH_SINCE.le(month)
                    .and(TANKERLOADS.PLAN_BATCH_TILL.ge(month)))
                    .or(loadingDate.eq(month)));
        } else if (periodType == ShippingPeriodType.PERIOD
                && searchCriteria.getSince() != null
                && searchCriteria.getTill() != null) {

            LocalDate since = searchCriteria.getSince().atDay(1);
            LocalDate till = searchCriteria.getTill().atDay(1);

            condition = condition.and((TANKERLOADS.PLAN_BATCH_SINCE.le(till)
                    .and(TANKERLOADS.PLAN_BATCH_TILL.ge(since)))
                    .or(loadingDate.le(till)
                            .and(loadingDate.ge(since))));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPortIds())) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.in(searchCriteria.getPortIds()));
        }

        if (searchCriteria.getLoadingStatus() != null) {
            if (searchCriteria.getLoadingStatus().equals(LoadingStatus.AWAITING)) {
                condition = condition.and(actualLoadingData.field(LOADING_DATE).isNull());
            } else {
                condition = condition.and(actualLoadingData.field(LOADING_DATE).isNotNull());
            }
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(TANKERLOADS.DELETED.isFalse());
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getCustomerIds())
                || searchCriteria.getMtrNode() != null
                || searchCriteria.getOilType() != null) {

            condition = condition.and(addPositionsCondition(searchCriteria));
        }

        if (StringUtils.hasText(searchCriteria.getTankerFlag())) {
            condition = condition.and(TANKERLOADS.TANKER_FLAG.likeIgnoreCase(
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getTankerFlag())));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getUnloadPointIds())) {
            condition = condition.and(addUnloadPointsCondition(searchCriteria.getUnloadPointIds(), tankerloadId));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TANKERLOADS.TANKER_ID.in(searchCriteria.getTankerIds()));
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

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TANKERLOADS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentConditionId()));
        }

        if (StringUtils.hasText(searchCriteria.getPosition())) {
            condition = condition.and(TANKERLOADS.LOADING_ORDER_POSITION.equalIgnoreCase(searchCriteria.getPosition()));
        }

        return condition;
    }

    private static Condition addPositionsCondition(SearchCriteria searchCriteria) {
        Condition condition = TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                .andNot(TANKERLOAD_POSITIONS.DELETED);

        var positionsSubquery = selectOne()
                .from(TANKERLOAD_POSITIONS);

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        Collection<UUID> customerIds = searchCriteria.getCustomerIds();
        if (!CollectionUtils.isEmpty(customerIds) || searchCriteria.getOilType() != null) {
            positionsSubquery = positionsSubquery
                .leftJoin(PLAN_BATCHES)
                    .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(CONTRACTS)
                    .on(TANKERLOAD_POSITIONS.SALES_CONTRACT_ID.eq(CONTRACTS.ID));

            if (!CollectionUtils.isEmpty(customerIds)) {
                Condition oilCondition = TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name());

                condition = condition.and(oilCondition.and(PLAN_BATCHES.CUSTOMER_ID.in(customerIds))
                        .or(not(oilCondition).and(CONTRACTS.CUSTOMER_ID.in(customerIds))));
            }

            if (searchCriteria.getOilType() != null) {
                condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
            }
        }

        return exists(positionsSubquery.where(condition));
    }

    public static Condition addUnloadPointsCondition(Collection<UUID> unloadPointIds, Field<UUID> tankerloadId) {
        val tankerloads = TANKERLOADS.as("tankerloads_exists");

        return exists(selectOne()
                .from(tankerloads)
                .leftJoin(LOADING_INSTRUCTIONS)
                    .on(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(tankerloads.ID))
                .leftJoin(LOADING_INSTRUCTION_UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID))
                .where(tankerloads.ID.eq(tankerloadId)
                        .and(coalesce(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID, tankerloads.UNLOAD_POINT_ID)
                                .in(unloadPointIds))));
    }

    public static Select<? extends Record> buildDestinations(Field<String> destinationsField,
                                                             Field<UUID> loadingInstructionId) {
        return select(arrayAgg(UNLOAD_POINTS.DESTINATION).as(destinationsField))
                .from(LOADING_INSTRUCTION_UNLOAD_POINTS)
                .join(UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .where(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId));
    }

    static Select<? extends Record> buildCargoFromTankerloadPositions(Tankerloads tankerloads) {

        return select(
                arrayAggDistinct(
                        jsonbObject(
                                key(IdentifiedName.Fields.name)
                                        .value(when(tankerloads.CARGO_TYPE.eq(CargoType.OIL.name()),
                                                OIL_TYPES.NAME)
                                                .otherwise(MATERIAL_TECHNICAL_RESOURCES.NAME)),
                                key(IdentifiedName.Fields.englishName)
                                        .value(when(tankerloads.CARGO_TYPE.eq(CargoType.OIL.name()),
                                                OIL_TYPES.ENGLISH_NAME)
                                                .otherwise(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME)))
                ).as(CARGO_NAMES))
                .from(TANKERLOAD_POSITIONS)
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(tankerloads.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED));
    }

    static Select<Record1<JSON>> buildPositionBasedContracts(Field<UUID> tankerloadId) {
        return select(jsonObject(
                key(ContractData.Fields.contractNumbers)
                        .value(arrayAggDistinct(getContractNumberField(CONTRACTS))),
                key(ContractData.Fields.customers)
                        .value(arrayAggDistinct(
                                jsonbObject(
                                        key(IdentifiedName.Fields.id)
                                                .value(COUNTERPARTIES.ID),
                                        key(IdentifiedName.Fields.name)
                                                .value(COUNTERPARTIES.NAME),
                                        key(IdentifiedName.Fields.englishName)
                                                .value(COUNTERPARTIES.ENGLISH_NAME))))))
                .from(CONTRACTS)
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(CONTRACTS.CUSTOMER_ID))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(tankerloadId)
                        .andNot(TANKERLOAD_POSITIONS.DELETED));
    }

    static List<NameHolder> buildCargoNames(Record record) {
        IdentifiedName[] items = record.get(CARGO_NAMES, IdentifiedName[].class);

        if (items == null || items.length == 0) {
            return List.of();
        }

        return Arrays.stream(items)
                .filter(item -> item.name() != null)
                .map(item -> new NameHolder(item.name(), item.englishName()))
                .toList();
    }

    static NameHolder buildSurveyor(Record record, Counterparties counterparties) {
        return Optional.ofNullable(record.get(counterparties.NAME))
                .map(n -> new NameHolder(n, record.get(counterparties.ENGLISH_NAME)))
                .orElse(null);
    }

    static List<String> buildContractNumbers(Record r,
                                             Field<JSONB> contractDataField) {
        return Optional.ofNullable(r.get(contractDataField, TankerloadsInfoView.ContractData.class))
                .map(TankerloadsInfoView.ContractData::contractNumbers)
                .orElseGet(Collections::emptyList);
    }

    static List<NameHolder> buildContractCustomers(Record r,
                                                   Field<JSONB> contractDataField) {

        return Optional.ofNullable(r.get(contractDataField, TankerloadsInfoView.ContractData.class))
                .map(TankerloadsInfoView.ContractData::customers)
                .map(customers -> customers.stream()
                        .map(c -> new NameHolder(c.name(), c.englishName()))
                        .toList())
                .orElseGet(Collections::emptyList);
    }

    @FieldNameConstants
    record ContractData(List<String> contractNumbers, List<IdentifiedName> customers) { }
}
