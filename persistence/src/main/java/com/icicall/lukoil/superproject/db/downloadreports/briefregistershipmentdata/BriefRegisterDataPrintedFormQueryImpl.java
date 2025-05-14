package com.icicall.lukoil.superproject.db.downloadreports.briefregistershipmentdata;

import com.icicall.lukoil.superproject.application.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataPrintedFormQuery;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterPipeShipmentDataPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterShipmentDataSearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.briefregistershipmentdata.BriefRegisterWaterShipmentDataPrintedForm;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.TransshipmentActs;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.enums.TransportationType.PIPE;
import static com.icicall.lukoil.superproject.common.web.enums.TransportationType.WATER;
import static com.icicall.lukoil.superproject.db.SeparatePattern.COMMA;
import static com.icicall.lukoil.superproject.db.Tables.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS;
import static com.icicall.lukoil.superproject.db.Tables.UNLOAD_POINTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.OilDensityMassConversionTablePositions.OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS;
import static com.icicall.lukoil.superproject.db.tables.OilDensityMassConversionTables.OIL_DENSITY_MASS_CONVERSION_TABLES;
import static com.icicall.lukoil.superproject.db.tables.RouteNodes.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActPositions.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActs.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DESTINATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GOST;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_RU;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BriefRegisterDataPrintedFormQueryImpl implements BriefRegisterShipmentDataPrintedFormQuery {
    private static final TransshipmentActs ACTS =  TRANSSHIPMENT_ACTS.as("acts");
    private static final Field<String> STRING_VALUE = field("string_value", String.class);
    private static final Field<BigDecimal> KBBL = field("kbbl", BigDecimal.class);
    private static final Field<String> OIL_NAME = field("oil_name", String.class);
    private static final Field<String> COUNTERPARTIES_NAME = field("counterparties_name", String.class);

    Jooq jooq;

    @Override
    public BriefRegisterShipmentDataPrintedForm perform(
            @NonNull BriefRegisterShipmentDataSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);
        val additionalVolumes = buildAdditionalVolume();
        val coefficients = buildCoefficients();
        val positionsInfo = buildPositionsInfo(searchCriteria);

        return fetchRecords(jooq.create()
                .withRecursive(availableMtrClasses)
                .select(TRANSSHIPMENT_ACTS.DATE,
                        ROUTE_NODES.NAME,
                        positionsInfo.field(DESTINATION),
                        tankerName.field(TANKER_NAME_RU).as(TANKER_NAME_RU),
                        UOMS.CODE,
                        TRANSSHIPMENT_ACTS.VALUE,
                        additionalVolumes.field(MASS_GOST),
                        additionalVolumes.field(MASS_GROSS),
                        additionalVolumes.field(BARREL_VOLUME),
                        coefficients.field(VALUE),
                        coefficients.field(KBBL),
                        positionsInfo.field(OIL_NAME),
                        positionsInfo.field(COUNTERPARTIES_NAME),
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE)
                .from(TRANSSHIPMENT_ACTS)
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACTS.UOM_ID.eq(UOMS.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(ROUTE_NODES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(ROUTE_NODES.ID))
                .join(availableMtrClasses)
                    .on(availableMtrClasses.field(CARGO_TYPE).eq(CargoType.OIL.name()))
                .crossApply(positionsInfo)
                .outerApply(additionalVolumes)
                .outerApply(coefficients)
                .outerApply(tankerName)
                .where(buildCondition(searchCriteria))
                .orderBy(ROUTE_NODES.NAME, TRANSSHIPMENT_ACTS.DATE));
    }

    private Condition buildCondition(@NonNull BriefRegisterShipmentDataSearchCriteria searchCriteria) {
        Condition condition = SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE.in(WATER.name(), PIPE.name());

        condition = condition.and(TRANSSHIPMENT_ACTS.DATE.between(
            searchCriteria.getSincePeriod().atDay(1), searchCriteria.getTillPeriod().atEndOfMonth()));

        condition = condition.and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL.name()));

        condition = condition.and(notExists(selectOne()
            .from(TRANSSHIPMENT_ACT_POSITIONS)
            .join(ACTS)
                .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(ACTS.ID))
            .join(TRANSSHIPMENT_ACT_TYPES)
                .on(ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
            .where(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .andNot(TRANSSHIPMENT_ACT_TYPES.OUTSIDE)
                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)));

        condition = condition.and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(
            ActionType.COMMISSION_ACCEPTANCE.name()));

        condition = condition.andNot(TRANSSHIPMENT_ACT_TYPES.OUTSIDE);

        return condition;
    }

    private Condition buildRestrictionsCondition(@NonNull BriefRegisterShipmentDataSearchCriteria searchCriteria) {
        return permittedRouteNodeCondition(
            searchCriteria.getUsername(),
            PLAN_BATCHES.DEPARTURE_POINT_ID,
            TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID)
            .and(buildUserRestrictionCondition(searchCriteria.getUsername(),
                SHIPMENT_CONDITIONS.ID,
                UUID.class,
                UserRestrictionType.SHIPMENT_CONDITION))
            .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                PLAN_BATCHES.PRODUCER_ID,
                PLAN_BATCHES.SALES_PLACE_ID));
    }

    private Select<? extends Record> buildAdditionalVolume() {
        return  select((max(when(UOMS.CODE.eq(TON), TRANSSHIPMENT_ACT_AMOUNTS.VALUE))).as(MASS_GOST),
            (max(when(UOMS.CODE.eq(TON_GROSS), TRANSSHIPMENT_ACT_AMOUNTS.VALUE))).as(MASS_GROSS),
            (max(when(UOMS.CODE.eq(BARREL), TRANSSHIPMENT_ACT_AMOUNTS.VALUE))).as(BARREL_VOLUME))
            .from(TRANSSHIPMENT_ACT_AMOUNTS)
            .join(UOMS)
                .on(TRANSSHIPMENT_ACT_AMOUNTS.UOM_ID.eq(UOMS.ID))
            .where(TRANSSHIPMENT_ACT_AMOUNTS.TRANSSHIPMENT_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID));
    }

    private Select<? extends Record> buildCoefficients() {
        val conversionTable = select(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID.as(ID),
                TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.STRING_VALUE.as(STRING_VALUE))
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .where(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE.eq("CONVERSION_TABLE_NUMBER"));

        val density20 = select(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID.as(ID),
                TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.VALUE.as(VALUE))
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .where(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE.eq("DENSITY_20"));

        return select(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS.KBBL.as(KBBL),
            density20.field(VALUE))
            .from(conversionTable)
            .join(density20)
                .on(density20.field(ID).eq(conversionTable.field(ID)))
            .leftJoin(OIL_DENSITY_MASS_CONVERSION_TABLES)
                .on(OIL_DENSITY_MASS_CONVERSION_TABLES.CODE.eq(conversionTable.field(STRING_VALUE)))
            .leftJoin(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS)
                .on(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS.OIL_DENSITY_MASS_CONVERSION_TABLE_ID
                    .eq(OIL_DENSITY_MASS_CONVERSION_TABLES.ID)
                    .and(OIL_DENSITY_MASS_CONVERSION_TABLE_POSITIONS.DENSITY_20.eq(density20.field(VALUE))))
            .where(TRANSSHIPMENT_ACTS.ID.eq(conversionTable.field(ID)));
    }

    private Select<? extends Record> buildPositionsInfo(
            @NonNull BriefRegisterShipmentDataSearchCriteria searchCriteria) {
        return select(groupConcatDistinct(OIL_TYPES.NAME)
            .separator(COMMA.getPattern()).as(OIL_NAME),
            groupConcatDistinct(COUNTERPARTIES.NAME)
            .separator(COMMA.getPattern()).as(COUNTERPARTIES_NAME),
            groupConcatDistinct(UNLOAD_POINTS.DESTINATION)
            .separator(COMMA.getPattern()).as(DESTINATION))
            .from(TRANSSHIPMENT_ACT_POSITIONS)
            .join(PLAN_BATCHES)
                .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
            .join(BUSINESS_OPERATIONS)
                .on(PLAN_BATCHES.BUSINESS_OPERATION_ID.eq(BUSINESS_OPERATIONS.ID))
            .leftJoin(TANKERLOAD_POSITIONS)
                .on(TANKERLOAD_POSITIONS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID))
            .leftJoin(TANKERLOADS)
                .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
            .leftJoin(UNLOAD_POINTS)
                .on(TANKERLOADS.UNLOAD_POINT_ID.eq(UNLOAD_POINTS.ID))
            .leftJoin(OIL_TYPES)
                .on(PLAN_BATCHES.OIL_TYPE_ID.eq(OIL_TYPES.ID))
            .leftJoin(COUNTERPARTIES)
                .on(COUNTERPARTIES.ID.eq(PLAN_BATCHES.PRODUCER_ID))
            .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .and(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(
                    PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION.name(),
                    PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()))
                .andNot(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                .and(TANKERLOAD_POSITIONS.DELETED.isDistinctFrom(true))
                .and(buildRestrictionsCondition(searchCriteria))
            .groupBy(TRANSSHIPMENT_ACTS.ID);
    }

    private BriefRegisterShipmentDataPrintedForm fetchRecords(Select<? extends Record> records) {
        List<BriefRegisterWaterShipmentDataPrintedForm> waterShipmentDataPrintedForms = new ArrayList<>();
        List<BriefRegisterPipeShipmentDataPrintedForm> pipeShipmentDataPrintedForms = new ArrayList<>();

        for (Record record : records) {
            String uomCode = record.get(UOMS.CODE);
            BigDecimal volumeTon = Optional.ofNullable(record.get(TRANSSHIPMENT_ACTS.VALUE))
                    .map(v -> v.multiply(getConversionRate(uomCode, TON)))
                    .orElse(BigDecimal.ZERO);
            Date shipmentDate = DateUtils.convertToDate(record.get(TRANSSHIPMENT_ACTS.DATE));

            if (record.get(SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE).equals(WATER.name())) {
                waterShipmentDataPrintedForms.add(BriefRegisterWaterShipmentDataPrintedForm.builder()
                        .shipmentDate(shipmentDate)
                        .routeNode(record.get(ROUTE_NODES.NAME))
                        .unloadPoint(record.get(DESTINATION))
                        .tanker(record.get(TANKER_NAME_RU))
                        .volumeTon(volumeTon)
                        .volumeTonGost(record.get(MASS_GOST))
                        .volumeTonGross(record.get(MASS_GROSS))
                        .volumeBarrels(record.get(BARREL_VOLUME))
                        .density20(record.get(VALUE))
                        .conversionCoefficient(record.get(KBBL))
                        .oilType(record.get(OIL_NAME))
                        .build());
            } else {
                pipeShipmentDataPrintedForms.add(BriefRegisterPipeShipmentDataPrintedForm.builder()
                        .shipmentDate(shipmentDate)
                        .routeNode(record.get(ROUTE_NODES.NAME))
                        .counterparty(record.get(COUNTERPARTIES_NAME))
                        .volumeTon(volumeTon)
                        .volumeTonGost(record.get(MASS_GOST))
                        .volumeTonGross(record.get(MASS_GROSS))
                        .volumeBarrels(record.get(BARREL_VOLUME))
                        .density20(record.get(VALUE))
                        .conversionCoefficient(record.get(KBBL))
                        .oilType(record.get(OIL_NAME))
                        .build());
            }
        }

        return new BriefRegisterShipmentDataPrintedForm(waterShipmentDataPrintedForms, pipeShipmentDataPrintedForms);
    }
}
