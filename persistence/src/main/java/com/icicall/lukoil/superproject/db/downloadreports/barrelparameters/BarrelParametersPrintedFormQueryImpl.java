package com.icicall.lukoil.superproject.db.downloadreports.barrelparameters;

import com.icicall.lukoil.superproject.application.downloadreports.barrelparameters.BarrelParametersPrintedFormQuery;
import com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedForm.BarrelParametersDetailPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.BarrelParametersPrintedFormTypeConverter;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Result;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType.PIPE;
import static com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType.PORT;
import static com.icicall.lukoil.superproject.common.web.downloadreports.barrelparameters.BarrelParametersPrintedFormType.RAILWAY;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITION_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.BusinessOperations.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.tables.OilTypes.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.tables.PlanBatches.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.tables.SalesPlaces.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.tables.ShipmentConditions.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActPositions.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActTypes.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActs.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.LinkedNextTransshipmentActPositionsView.buildActInPreviousActNumber;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SALES_PLACE;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static com.icicall.lukoil.superproject.domain.main.enums.CargoType.OIL;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType.COMMISSION_ACCEPTANCE;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BarrelParametersPrintedFormQueryImpl implements BarrelParametersPrintedFormQuery {
    private static final Field<String> BARREL_PARAMETERS_TYPE = field("BARREL_PARAMETERS_TYPE", String.class);

    Jooq jooq;

    @Override
    public BarrelParametersPrintedForm perform(@NonNull BarrelParametersSearchCriteria searchCriteria) {
        val availableCargoTypes = buildUniqueUserCargoTypeRestrictions(searchCriteria.getUsername());
        val barrel = TRANSSHIPMENT_ACT_POSITION_AMOUNTS.as("barrel");

        val barrelParameterType = when(SHIPMENT_CONDITIONS.CODE.eq(ShipmentCondition.SEA), inline(PORT.name()))
                .when(SHIPMENT_CONDITIONS.CODE.eq(ShipmentCondition.PIPE), inline(PIPE.name()))
                .when(SHIPMENT_CONDITIONS.CODE.eq(ShipmentCondition.RAILWAY), inline(RAILWAY.name()));

        val convertedNetAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        val query = jooq.create()
                .select(barrelParameterType.as(BARREL_PARAMETERS_TYPE),
                        SALES_PLACES.NAME.as(SALES_PLACE),
                        OIL_TYPES.NAME.as(OIL_TYPE),
                        sum(convertedNetAmount).as(NET_MASS_IN_TONS),
                        sum(barrel.VALUE).as(BARREL_VOLUME))
                .from(TRANSSHIPMENT_ACTS)
                .join(availableCargoTypes)
                    .on(availableCargoTypes.field(CARGO_TYPE).eq(TRANSSHIPMENT_ACTS.CARGO_TYPE))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENT_CONDITIONS.ID.eq(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .join(BUSINESS_OPERATIONS)
                    .on(BUSINESS_OPERATIONS.ID.eq(PLAN_BATCHES.BUSINESS_OPERATION_ID))
                .leftJoin(SALES_PLACES)
                    .on(SALES_PLACES.ID.eq(PLAN_BATCHES.SALES_PLACE_ID))
                .leftJoin(OIL_TYPES)
                    .on(OIL_TYPES.ID.eq(PLAN_BATCHES.OIL_TYPE_ID))
                .leftJoin(barrel)
                    .on(barrel.POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)
                            .and(barrel.UOM_ID.eq(select(UOMS.ID)
                                    .from(UOMS)
                                    .where(UOMS.CODE.eq(BARREL)))))
                .where(buildCondition(searchCriteria))
                .groupBy(BARREL_PARAMETERS_TYPE, SALES_PLACE, OIL_TYPE);

        Field<?>[] keys = {
                BARREL_PARAMETERS_TYPE
        };

        Field<?>[] values = {
                SALES_PLACE,
                OIL_TYPE,
                NET_MASS_IN_TONS,
                BARREL_VOLUME,
        };

        var printedForm = new BarrelParametersPrintedForm(
                searchCriteria.getSincePeriod(), searchCriteria.getTillPeriod());

        return convert(printedForm, query.fetchGroups(keys, values));
    }

    private Condition buildCondition(BarrelParametersSearchCriteria searchCriteria) {
        LocalDate dateSince = searchCriteria.getSincePeriod().atDay(1);
        LocalDate dateTill = searchCriteria.getTillPeriod().atEndOfMonth();

        Condition shipmentCondition = SHIPMENT_CONDITIONS.CODE.in(
                ShipmentCondition.SEA,
                ShipmentCondition.PIPE,
                ShipmentCondition.RAILWAY);

        Condition commissionOil = BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(
                PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION.name(),
                PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION.name());

        Condition condition = TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(OIL.name())
                .and(TRANSSHIPMENT_ACTS.DATE.between(dateSince, dateTill))
                .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.ne(COMMISSION_ACCEPTANCE.name()))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(PLAN_BATCHES.DELETED.isFalse())
                .and(shipmentCondition)
                .and(commissionOil);

        String username = searchCriteria.getUsername();

        condition = condition.and(buildProducerSalesPlaceRestriction(
                        username,
                        PLAN_BATCHES.PRODUCER_ID,
                        PLAN_BATCHES.SALES_PLACE_ID))
                .and(permittedRouteNodeCondition(
                        username,
                        PLAN_BATCHES.DEPARTURE_POINT_ID,
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID)
                );

        condition = condition.and(buildUserRestrictionCondition(username,
                SHIPMENT_CONDITIONS.ID,
                UUID.class,
                UserRestrictionType.SHIPMENT_CONDITION));

        condition = condition.and(notExists(buildActInPreviousActNumber(TRANSSHIPMENT_ACTS.ID)));

        return condition;
    }

    private BarrelParametersPrintedForm convert(BarrelParametersPrintedForm printedForm,
                                                Map<Record, Result<Record>> entries) {
        val barrelParameterPrintedFormTypeConverter = new BarrelParametersPrintedFormTypeConverter();

        for (Map.Entry<Record, Result<Record>> entry : entries.entrySet()) {
            val currentBarrelParameterType = entry.getKey()
                    .get(BARREL_PARAMETERS_TYPE, barrelParameterPrintedFormTypeConverter);

            var barrelParameterDetails = entry.getValue()
                    .stream()
                    .map(this::buildBarrelParameterDetail)
                    .collect(Collectors.toList());

            printedForm.put(currentBarrelParameterType, barrelParameterDetails);
        }

        return printedForm;
    }

    private BarrelParametersDetailPrintedForm buildBarrelParameterDetail(Record record) {
        return BarrelParametersDetailPrintedForm.builder()
                .salesPlace(record.get(SALES_PLACE))
                .oilType(record.get(OIL_TYPE))
                .netMass(record.get(NET_MASS_IN_TONS))
                .volumeBarrels(record.get(BARREL_VOLUME))
                .build();
    }
}
