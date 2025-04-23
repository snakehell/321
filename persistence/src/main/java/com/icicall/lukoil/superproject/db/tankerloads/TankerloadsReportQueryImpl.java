package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadsReportQuery;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingStatus;
import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.SeparatePattern.COMMA;
import static com.icicall.lukoil.superproject.db.SeparatePattern.REPORT_NEXT_LINE;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTIONS;
import static com.icicall.lukoil.superproject.db.Tables.LOADING_INSTRUCTION_UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.CARGO_NAME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadsInfoView.buildCondition;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DESTINATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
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
        val cargoNames = buildCargoFromTankerloadPositions();
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, getTankerloadDateForTankerName(TANKERLOADS));
        val unloadPoints = buildUnloadPointsInfo();
        val contractNumbersField = field("contract_numbers", String.class);
        val contracts = buildContractsInfo(contractNumbersField);

        return jooq.create()
                .select(TANKERLOADS.ID,
                        TANKERLOADS.CARGO_TYPE,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.DELETED,
                        TANKERLOADS.TANKER_FLAG,
                        TANKERS.IMO,
                        TANKERS.MMSI,
                        actualLoadingData.field(LOADING_DATE),
                        TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME,
                        actualLoadingData.field(SHIPPED_VOLUME),
                        actualLoadingData.field(MASS_GROSS),
                        actualLoadingData.field(BARREL_VOLUME),
                        LOADING_INSTRUCTIONS.ID,
                        COUNTERPARTIES.NAME,
                        LOADING_INSTRUCTIONS.NUMBER,
                        unloadPoints.field(DESTINATION),
                        volume.field(LOADING_INSTRUCTION_VOLUME),
                        LOADING_INSTRUCTIONS.CREATION_DATE,
                        LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE,
                        contractNumbersField,
                        cargoNames.field(CARGO_NAME),
                        field(exists(checkPositionsExists(TANKERLOADS.ID))).as(HAS_LINKED_POSITIONS),
                        tankerName.field(TANKER_NAME_ENGLISH),
                        tankerName.field(TANKER_NAME_RU),
                        surveyors.NAME)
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
                .outerApply(volume)
                .outerApply(cargoNames)
                .outerApply(actualLoadingData)
                .outerApply(tankerName)
                .outerApply(unloadPoints)
                .outerApply(contracts)
                .where(buildCondition(searchCriteria, actualLoadingData))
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

                    return TankerloadReportDto.builder()
                            .id(r.get(TANKERLOADS.ID))
                            .cargoType(r.get(TANKERLOADS.CARGO_TYPE, cargoTypeConverter))
                            .departurePointName(r.get(ROUTE_NODES.NAME))
                            .shippingDateSince(r.get(TANKERLOADS.SHIPPING_DATE_SINCE))
                            .shippingDateTill(r.get(TANKERLOADS.SHIPPING_DATE_TILL))
                            .loadingOrderPosition(r.get(TANKERLOADS.LOADING_ORDER_POSITION))
                            .tanker(tanker)
                            .deleted(r.get(TANKERLOADS.DELETED))
                            .hasLinkedPositions(r.get(HAS_LINKED_POSITIONS))
                            .actualLoadingDate(actualLoadingDate)
                            .loadingStatus(loadingStatus)
                            .plannedGrossVolume(r.get(TANKERLOADS.PLANNED_GROSS_LOADING_VOLUME))
                            .shippedVolume(r.get(actualLoadingData.field(SHIPPED_VOLUME)))
                            .shippedGross(r.get(actualLoadingData.field(MASS_GROSS)))
                            .shippedBarrels(r.get(actualLoadingData.field(BARREL_VOLUME)))
                            .loadingInstructionId(r.get(LOADING_INSTRUCTIONS.ID))
                            .loadingInstructionDestination(r.get(unloadPoints.field(DESTINATION)))
                            .loadingInstructionCreationDate(r.get(LOADING_INSTRUCTIONS.CREATION_DATE))
                            .charterPartyDate(r.get(LOADING_INSTRUCTIONS.CHARTER_PARTY_DATE))
                            .contracts(r.get(contractNumbersField))
                            .loadingInstructionCustomerName(r.get(COUNTERPARTIES.NAME))
                            .loadingInstructionVolume(r.get(volume.field(LOADING_INSTRUCTION_VOLUME)))
                            .loadingInstructionNumber(r.get(LOADING_INSTRUCTIONS.NUMBER))
                            .tankerFlag(r.get(TANKERLOADS.TANKER_FLAG))
                            .cargo(r.get(cargoNames.field(CARGO_NAME)))
                            .surveyorName(r.get(surveyors.NAME))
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

    private Select<? extends Record> buildContractsInfo(Field<String> contractNumbersField) {
        return select(groupConcatDistinct(getContractNumberField(CONTRACTS))
                .separator(REPORT_NEXT_LINE.getPattern()).as(contractNumbersField))
                .from(CONTRACTS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .join(TANKERLOAD_POSITIONS)
                    .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .where(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED));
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

    private Select<? extends Record> buildCargoFromTankerloadPositions() {
        String stringPattern = REPORT_NEXT_LINE.getPattern();

        return select(when(TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name()),
                groupConcatDistinct(OIL_TYPES.NAME)
                        .separator(stringPattern))
                .otherwise(groupConcatDistinct(MATERIAL_TECHNICAL_RESOURCES.NAME)
                        .separator(stringPattern))
                .as(CARGO_NAME))
                .from(TANKERLOAD_POSITIONS)
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID)
                        .andNot(TANKERLOAD_POSITIONS.DELETED));
    }
}
