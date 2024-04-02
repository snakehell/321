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
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.DatePart;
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
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.LOADING_DATE;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.SHIPPED_VOLUME;
import static com.icicall.lukoil.superproject.db.tankerloads.TankerloadActualLoadingDataView.buildActualLoadingDataJoin;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.trunc;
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
    private static final Field<String> CARGO_NAME = field("cargo_name", String.class);
    private static final Field<String> DESTINATION = field("destination", String.class);

    @Override
    public List<TankerloadReportDto> perform(SearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val actualLoadingData = buildActualLoadingDataJoin(TANKERLOADS.ID);
        val cargoTypeConverter = new CargoTypeConverter();
        val volume = buildLoadingInstructionVolumeInfo(LOADING_INSTRUCTIONS.ID);
        val cargoNames = buildCargoFromTankerloadPositions();
        val dateForTankerName = when(TANKERLOADS.TRANSFERRING,
                QueryUtils.getLastDayOfMonthForYearMonth(TANKERLOADS.PLAN_BATCH_TILL))
                .otherwise(TANKERLOADS.SHIPPING_DATE_TILL);
        val tankerName = TankerNamesView.getTankerNameByDate(TANKERS.ID, dateForTankerName);
        val unloadPoints = buildUnloadPointsInfo();

        return jooq.create()
                .select(TANKERLOADS.ID,
                        TANKERLOADS.CARGO_TYPE,
                        ROUTE_NODES.NAME,
                        TANKERLOADS.SHIPPING_DATE_SINCE,
                        TANKERLOADS.SHIPPING_DATE_TILL,
                        TANKERLOADS.LOADING_ORDER_POSITION,
                        TANKERLOADS.DELETED,
                        TANKERLOADS.FLAG,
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
                        cargoNames.field(CARGO_NAME),
                        field(exists(checkTankerloadPositionsExists(TANKERLOADS.ID))).as(HAS_LINKED_POSITIONS),
                        tankerName.field(TANKER_NAME_ENGLISH),
                        tankerName.field(TANKER_NAME_RU))
                .from(TANKERLOADS)
                .join(availableCargoTypes).on(TANKERLOADS.CARGO_TYPE.eq(availableCargoTypes.field(CARGO_TYPE)))
                .join(ROUTE_NODES).on(TANKERLOADS.DEPARTURE_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(TANKERS).on(TANKERLOADS.TANKER_ID.eq(TANKERS.ID))
                .leftJoin(LOADING_INSTRUCTIONS).on(LOADING_INSTRUCTIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID))
                .leftJoin(COUNTERPARTIES).on(LOADING_INSTRUCTIONS.CUSTOMER_ID.eq(COUNTERPARTIES.ID))
                .outerApply(volume)
                .outerApply(cargoNames)
                .outerApply(actualLoadingData)
                .outerApply(tankerName)
                .outerApply(unloadPoints)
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
                            .loadingInstructionCustomerName(r.get(COUNTERPARTIES.NAME))
                            .loadingInstructionVolume(r.get(volume.field(LOADING_INSTRUCTION_VOLUME)))
                            .loadingInstructionNumber(r.get(LOADING_INSTRUCTIONS.NUMBER))
                            .tankerFlag(r.get(TANKERLOADS.FLAG))
                            .cargo(r.get(cargoNames.field(CARGO_NAME)))
                            .build();
                });
    }

    private Select<? extends Record> buildCargoFromTankerloadPositions() {
        return select(when(TANKERLOADS.CARGO_TYPE.eq(CargoType.OIL.name()),
                groupConcatDistinct(OIL_TYPES.NAME)
                        .separator(", </br>"))
                .otherwise(groupConcatDistinct(MATERIAL_TECHNICAL_RESOURCES.NAME)
                        .separator(", </br>"))
                .as(CARGO_NAME))
                .from(TANKERLOAD_POSITIONS)
                .leftJoin(PLAN_BATCHES)
                    .on(TANKERLOAD_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(OIL_TYPES)
                    .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
                .leftJoin(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID));
    }

    private Select<? extends Record> buildLoadingInstructionVolumeInfo(@NotNull Field<UUID> loadingInstructionId) {
        return select(sum(TANKERLOAD_POSITIONS.NET_VOLUME).as(LOADING_INSTRUCTION_VOLUME))
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.LOADING_INSTRUCTION_ID.eq(loadingInstructionId));
    }

    private Select<? extends Record> buildUnloadPointsInfo() {
        return select(groupConcatDistinct(UNLOAD_POINTS.DESTINATION).separator(", ").as(DESTINATION))
                .from(LOADING_INSTRUCTION_UNLOAD_POINTS)
                .join(UNLOAD_POINTS)
                    .on(LOADING_INSTRUCTION_UNLOAD_POINTS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
                .where(LOADING_INSTRUCTION_UNLOAD_POINTS.LOADING_INSTRUCTION_ID.eq(LOADING_INSTRUCTIONS.ID));
    }

    private Condition buildCondition(SearchCriteria searchCriteria,
                                     Select<? extends Record> actualLoadingData) {
        Condition condition = noCondition();

        if (searchCriteria.getMonth() != null) {
            LocalDate month = searchCriteria.getMonth().atDay(1);

            condition = condition.and((TANKERLOADS.PLAN_BATCH_SINCE.le(month)
                    .and(TANKERLOADS.PLAN_BATCH_TILL.ge(month)))
                    .or(trunc(actualLoadingData.field(LOADING_DATE), DatePart.MONTH).eq(month)));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(TANKERLOADS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getPort() != null) {
            condition = condition.and(TANKERLOADS.DEPARTURE_POINT_ID.eq(searchCriteria.getPort().getId()));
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

        if (searchCriteria.getCustomer() != null
                || searchCriteria.getMtrNode() != null
                || searchCriteria.getOilType() != null) {

            condition = condition.and(addPositionsCondition(searchCriteria));
        }

        return condition;
    }

    private Condition addPositionsCondition(SearchCriteria searchCriteria) {
        Condition condition = TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(TANKERLOADS.ID);

        var positionsSubquery = selectOne()
                .from(TANKERLOAD_POSITIONS);

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(TANKERLOAD_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getCustomer() != null || searchCriteria.getOilType() != null) {
            positionsSubquery = positionsSubquery
                    .leftJoin(PLAN_BATCHES)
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

    private Select<? extends Record> checkTankerloadPositionsExists(@NotNull Field<UUID> tankerload) {
        return selectOne()
                .from(TANKERLOAD_POSITIONS)
                .where(TANKERLOAD_POSITIONS.TANKERLOAD_ID.eq(tankerload));
    }
}
