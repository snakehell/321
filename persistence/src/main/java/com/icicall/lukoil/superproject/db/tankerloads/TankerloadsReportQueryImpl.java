package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsReportQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.SeparatePattern.COMMA;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.ActsData;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.buildActsSelection;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.buildCharterPartyDatesCondition;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadLoadingInfoQueryUtils.summarizeVolumeData;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.CARGO_NAMES;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCargoFromTankerloadPositions;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCargoNames;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildContractCustomers;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildContractNumbers;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildPositionBasedContracts;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildSurveyor;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DESTINATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.arrayAgg;
import static org.jooq.impl.DSL.arrayAggDistinct;
import static org.jooq.impl.DSL.cardinality;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.jsonObject;
import static org.jooq.impl.DSL.key;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadsReportQueryImpl implements TankerloadsReportQuery {
    Jooq jooq;
    private static final Field<BigDecimal> LOADING_INSTRUCTION_VOLUME = field(
            "loading_instruction_volume", BigDecimal.class);
    private static final Field<Boolean> HAS_LINKED_POSITIONS = field("has_linked_positions", Boolean.class);

    @Override
    public List<TankerloadReportDto> perform(SearchCriteria searchCriteria) {
        val surveyors = COUNTERPARTIES.as("surveyors");
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        val cargoTypeConverter = new CargoTypeConverter();
        val volume = buildLoadingInstructionVolumeInfo(LOADING_INSTRUCTIONS.ID);
        val cargoNames = buildCargoFromTankerloadPositions(TANKERLOADS);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val unloadPoints = buildUnloadPointsInfo();
        val contractDataField = field("contract_data", JSONB.class);
        val contracts = buildContractsInfo(contractDataField,
                LOADING_INSTRUCTIONS.ID,
                TANKERLOADS.ID,
                TANKERLOADS.CARGO_TYPE);
        val transshipmentActsDataField = field("transshipment_acts_data", JSONB[].class);
        val transshipmentActsData = buildActsData(transshipmentActsDataField, searchCriteria);

        return jooq.create()
                .select(TANKERLOADS.ID,
                        TANKERLOADS.CARGO_TYPE,
                        ROUTE_NODES.NAME,
                        ROUTE_NODES.ENGLISH_NAME,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.DELETED,
                        TANKERLOADS.TANKER_FLAG,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        actualLoadingData.field(LOADING_DATE),
                        TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME,
                        transshipmentActsDataField,
                        LOADING_INSTRUCTIONS.ID,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ENGLISH_NAME,
                        LOADING_INSTRUCTIONS.NUMBER,
                        coalesce(unloadPoints.field(DESTINATION), UNLOAD_POINTS.DESTINATION).as(DESTINATION),
                        volume.field(LOADING_INSTRUCTION_VOLUME),
                        LOADING_INSTRUCTIONS.CREATION_DATE,
                        LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE,
                        contractDataField,
                        cargoNames.field(CARGO_NAMES),
                        field(exists(checkPositionsExists(TANKERLOADS.ID))).as(HAS_LINKED_POSITIONS),
                        tankerName.field(TANKER_NAME_ENGLISH),
                        tankerName.field(TANKER_NAME_RU),
                        surveyors.NAME,
                        surveyors.ENGLISH_NAME)
                .from(TANKERLOADS)
                .join(availableCargoTypes)
                    .on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .join(ROUTE_NODES)
                    .on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(TANKERS)
                    .on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(LOADING_INSTRUCTIONS)
                    .on(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(LOADING_INSTRUCTIONS.CUSTOMER_ID.eq(COUNTERPARTIES.ID))
                .leftJoin(surveyors)
                    .on(TANKERLOADS.SURVEYOR_ID.eq(surveyors.ID))
                .leftJoin(UNLOAD_POINTS)
                    .on(UNLOAD_POINTS.ID.eq(TANKERLOADS.UNLOAD_POINT_ID))
                .outerApply(volume)
                .outerApply(cargoNames)
                .outerApply(actualLoadingData)
                .outerApply(transshipmentActsData)
                .outerApply(tankerName)
                .outerApply(unloadPoints)
                .outerApply(contracts)
                .where(buildCondition(searchCriteria, actualLoadingData, transshipmentActsDataField, TANKERLOADS.ID))
                .fetch(r -> {
                    TankerDto tanker = TankerDto.builder()
                            .name(r.get(tankerName.field(TANKER_NAME_RU)))
                            .englishName(r.get(tankerName.field(TANKER_NAME_ENGLISH)))
                            .imo(r.get(TANKERS.IMO))
                            .mmsi(r.get(TANKERS.MMSI))
                            .build();

                    LocalDate actualLoadingDate = r.get(actualLoadingData.field(LOADING_DATE));
                    LoadingStatus loadingStatus = actualLoadingDate == null
                            ? LoadingStatus.AWAITING
                            : LoadingStatus.LOADED;

                    List<NameHolder> customers = Optional.ofNullable(r.get(COUNTERPARTIES.NAME))
                            .map(name -> new NameHolder(name, r.get(COUNTERPARTIES.ENGLISH_NAME)))
                            .map(List::of)
                            .orElseGet(() -> buildContractCustomers(r, contractDataField));

                    return TankerloadReportDto.builder()
                            .id(r.get(TANKERLOADS.ID))
                            .cargoType(r.get(TANKERLOADS.CARGO_TYPE, cargoTypeConverter))
                            .departurePoint(new NameHolder(r.get(ROUTE_NODES.NAME), r.get(ROUTE_NODES.ENGLISH_NAME)))
                            .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                            .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                            .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                            .tanker(tanker)
                            .deleted(r.get(TANKERLOADS.DELETED))
                            .hasLinkedPositions(r.get(HAS_LINKED_POSITIONS))
                            .actualLoadingDate(actualLoadingDate)
                            .loadingStatus(loadingStatus)
                            .plannedGrossVolume(r.get(TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME))
                            .shippedVolume(summarizeVolumeData(r, transshipmentActsDataField, ActsData::getNetVolume))
                            .shippedGross(summarizeVolumeData(r, transshipmentActsDataField, ActsData::getGrossVolume))
                            .shippedBarrels(summarizeVolumeData(r,
                                    transshipmentActsDataField,
                                    ActsData::getBarrelVolume))
                            .loadingInstructionId(r.get(LOADING_INSTRUCTIONS.ID))
                            .destination(r.get(DESTINATION))
                            .loadingInstructionCreationDate(r.get(LOADING_INSTRUCTIONS.CREATION_DATE))
                            .charterPartyDate(r.get(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE))
                            .contractNumbers(buildContractNumbers(r, contractDataField))
                            .customers(customers)
                            .loadingInstructionVolume(r.get(volume.field(LOADING_INSTRUCTION_VOLUME)))
                            .loadingInstructionNumber(r.get(LOADING_INSTRUCTIONS.NUMBER))
                            .tankerFlag(r.get(TANKERLOADS.TANKER_FLAG))
                            .cargoNames(buildCargoNames(r))
                            .surveyor(buildSurveyor(r, surveyors))
                            .build();
                });
    }

    private Select<? extends Record> buildLoadingInstructionVolumeInfo(@NotNull Field<UUID> loadingInstructionId) {
        return select(sum(TANKERLOAD_POSITIONS.NET_VOLUME).as(LOADING_INSTRUCTION_VOLUME))
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId))
                    .andNot(TANKERLOAD_POSITIONS.DELETED);
    }

    private Select<? extends Record> buildUnloadPointsInfo() {
        return select(groupConcatDistinct(UNLOAD_POINTS.DESTINATION).separator(COMMA.getPattern()).as(DESTINATION))
            .from(LOADING_INSTRUCTION_UNLOAD_POINTS)
            .join(UNLOAD_POINTS)
                .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
            .where(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID));
    }

    private Select<? extends Record> buildContractsInfo(Field<JSONB> contractDataField,
                                                        Field<UUID> loadingInstructionId,
                                                        Field<UUID> tankerloadId,
                                                        Field<String> cargoType) {

        return select(when(cargoType.eq(CargoType.OIL.name()),
                select(jsonObject(
                        key(TankerloadsInfoView.ContractData.Fields.contractNumbers)
                                .value(arrayAggDistinct(getContractNumberField(CONTRACTS))),
                        key(TankerloadsInfoView.ContractData.Fields.customers)
                                .value(inline(null, JSONB[].class))))
                        .from(CONTRACTS)
                        .join(PLAN_BATCHES)
                            .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                        .join(TANKERLOAD_POSITIONS)
                            .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                        .where(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId)
                                .andNot(TANKERLOAD_POSITIONS.DELETED))
                ).otherwise(buildPositionBasedContracts(tankerloadId))
                .as(contractDataField));
    }

    private Select<? extends Record> checkPositionsExists(@NotNull Field<UUID> tankerloadId) {
        return selectOne()
                .from(TANKERLOAD_POSITIONS)
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID)
                            .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(tankerloadId))
                    .andNot(TANKERLOAD_POSITIONS.DELETED);
    }

    private Select<? extends Record> buildActsData(@NonNull Field<JSONB[]> transshipmentActsDataField,
                                                   @NonNull SearchCriteria searchCriteria) {

        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val gross = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("gross");
        val grossJoinCondition = gross.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                .and(gross.UOM_ID.eq(select(UOMS.ID)
                        .from(UOMS)
                        .where(UOMS.CODE.eq(TON_GROSS))));
        val barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("barrel");
        val barrelJoinCondition = barrel.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                .and(barrel.UOM_ID.eq(select(UOMS.ID)
                        .from(UOMS)
                        .where(UOMS.CODE.eq(BARREL))));
        val actsDataField = arrayAgg(
                jsonObject(
                        key(ActsData.Fields.netVolume).value(convertedPositionAmount),
                        key(ActsData.Fields.grossVolume).value(gross.VALUE),
                        key(ActsData.Fields.barrelVolume).value(barrel.VALUE)))
                .as(transshipmentActsDataField);

        return buildActsSelection(actsDataField,
                false,
                TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID),
                List.of(Pair.of(gross, grossJoinCondition), Pair.of(barrel, barrelJoinCondition)),
                searchCriteria);
    }

    private Condition buildCondition(@NonNull SearchCriteria searchCriteria,
                                     @NonNull Select<? extends Record> actualLoadingData,
                                     @NonNull Field<JSONB[]> transshipmentActsDataField,
                                     @NonNull Field<UUID> tankerloadId) {

        Condition condition = TankerloadsInfoView.buildCondition(searchCriteria, actualLoadingData, tankerloadId)
                .and(buildCharterPartyDatesCondition(searchCriteria));

        if (searchCriteria.getShipDateSince() != null
                || searchCriteria.getShipDateTill() != null
                || searchCriteria.getBillOfLadingDateSince() != null
                || searchCriteria.getBillOfLadingDateTill() != null) {

            condition = condition.and(cardinality(transshipmentActsDataField).gt(0));
        }

        return condition;
    }
}
