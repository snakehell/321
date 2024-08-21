package com.icicall.lukoil.superproject.db.downloadreports.oilquality;

import com.icicall.lukoil.superproject.application.downloadreports.oilquality.OilQualityPrintedFormQuery;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityPrintedForm.OilQualityDetailPrintedForm;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualitySearchCriteria;
import com.icicall.lukoil.superproject.common.web.downloadreports.oilquality.OilQualityType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.OilQualityTypeConverter;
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
import org.jooq.Result;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.ShipmentCondition.SEA;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.BARREL;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON_GROSS;
import static com.icicall.lukoil.superproject.common.utils.DateUtils.convertToDate;
import static com.icicall.lukoil.superproject.db.SeparatePattern.PRINTED_FORM_NEXT_LINE;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SALES_PLACES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_AMOUNTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.BusinessOperations.BUSINESS_OPERATIONS;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActPositions.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.BARREL_VOLUME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_CONCENTRATION;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CHLORINE_SALTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.MASS_GROSS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NET_MASS_IN_TONS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_15_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.OIL_DENSITY_AT_20_DEGREES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_TELEGRAM_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SEDIMENTS_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.SULFUR_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.WATER_MASS_PERCENTAGE;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static com.icicall.lukoil.superproject.domain.main.enums.CargoType.OIL;
import static com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType.AGENT_OIL;
import static com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType.COMMISSION_OIL_WITHOUT_TRANSPORTATION;
import static com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType.COMMISSION_OIL_WITH_TRANSPORTATION;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.ActionType.DISPATCH;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.DENSITY_15;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.DENSITY_20;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_CHLORINE_SALTS_MG;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_SEDIMENTS;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_SULFUR;
import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.OilQualityIndicator.MASS_FRACTION_WATER;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilQualityPrintedFormQueryImpl implements OilQualityPrintedFormQuery {
    private static final TransshipmentActs ACTS =  TRANSSHIPMENT_ACTS.as("acts");
    private static final Field<String> ACTION_TYPE = field("action_type", String.class);
    private static final Field<String> OIL_QUALITY_TYPE = field("oil_quality_type", String.class);
    private static final Field<String> SALES_PLACE = field("sales_place", String.class);
    private static final Field<String> OIL_TYPE = field("oil_type", String.class);
    private static final Field<String> PRODUCER = field("producer", String.class);
    private static final Field<String> SHIPMENT_CONDITION_CODE = field("shipment_condition_code", String.class);
    private static final Field<Boolean> IS_COMMISSION = field("is_commission", Boolean.class);
    private static final Field<Boolean> IS_AGENT = field("is_agent", Boolean.class);
    private static final Field<Integer> TANKER_ID = field("tanker_id", Integer.class);

    Jooq jooq;

    @Override
    public OilQualityPrintedForm perform(@NonNull OilQualitySearchCriteria searchCriteria) {
        val acts = getActs(searchCriteria);

        Field<?>[] keys = {
                OIL_QUALITY_TYPE
        };

        Field<?>[] values = {
                DOCUMENT_NUMBER,
                DOCUMENT_DATE,
                SALES_PLACE,
                OIL_TYPE,
                TANKER_NAME_ENGLISH,
                ROUTE_TELEGRAM_NUMBER,
                PRODUCER,
                MASS_GROSS,
                NET_MASS_IN_TONS,
                BARREL_VOLUME,
                WATER_MASS_PERCENTAGE,
                CHLORINE_SALTS_MASS_PERCENTAGE,
                SEDIMENTS_MASS_PERCENTAGE,
                SULFUR_MASS_PERCENTAGE,
                CHLORINE_SALTS_MASS_CONCENTRATION,
                OIL_DENSITY_AT_20_DEGREES,
                OIL_DENSITY_AT_15_DEGREES
        };

        var printedForm = new OilQualityPrintedForm(searchCriteria.getSincePeriod(), searchCriteria.getTillPeriod());

        return convert(printedForm, acts.fetchGroups(keys, values));
    }

    private Select<? extends Record> getActs(@NonNull OilQualitySearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());

        val gross = TRANSSHIPMENT_ACT_AMOUNTS.as("gross");
        val barrel = TRANSSHIPMENT_ACT_AMOUNTS.as("barrel");

        val recalcParams = buildVolumeWeightRecalcParams();

        val planBatchInfo = buildPlanBatchInfo();

        val oilQualityType = buildOilQualityType(planBatchInfo);

        val tankerName = TankerNamesView.getTankerNameByDate(TRANSSHIPMENT_ACTS.TANKER_ID, TRANSSHIPMENT_ACTS.DATE);

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .select(oilQualityType.as(OIL_QUALITY_TYPE),
                        TRANSSHIPMENT_ACTS.NUMBER.as(DOCUMENT_NUMBER),
                        TRANSSHIPMENT_ACTS.DATE.as(DOCUMENT_DATE),
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.as(ACTION_TYPE),
                        TRANSSHIPMENT_ACTS.TANKER_ID.as(TANKER_ID),
                        tankerName.field(TANKER_NAME_ENGLISH),
                        gross.VALUE.as(MASS_GROSS),
                        TRANSSHIPMENT_ACTS.VALUE.as(NET_MASS_IN_TONS),
                        barrel.VALUE.as(BARREL_VOLUME),
                        recalcParams.field(WATER_MASS_PERCENTAGE),
                        recalcParams.field(CHLORINE_SALTS_MASS_PERCENTAGE),
                        recalcParams.field(SEDIMENTS_MASS_PERCENTAGE),
                        recalcParams.field(SULFUR_MASS_PERCENTAGE),
                        recalcParams.field(CHLORINE_SALTS_MASS_CONCENTRATION),
                        recalcParams.field(OIL_DENSITY_AT_20_DEGREES),
                        recalcParams.field(OIL_DENSITY_AT_15_DEGREES),
                        planBatchInfo.field(SALES_PLACE),
                        planBatchInfo.field(OIL_TYPE),
                        planBatchInfo.field(ROUTE_TELEGRAM_NUMBER),
                        planBatchInfo.field(PRODUCER),
                        SHIPMENT_CONDITIONS.CODE.as(SHIPMENT_CONDITION_CODE)
                )
                        .from(TRANSSHIPMENT_ACTS)
                        .join(TRANSSHIPMENT_ACT_TYPES)
                            .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                        .join(availableMtrClasses)
                            .on(availableMtrClasses.field(CARGO_TYPE).eq(OIL.name()))
                        .join(SHIPMENT_CONDITIONS)
                            .on(SHIPMENT_CONDITIONS.ID.eq(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID))
                        .leftJoin(gross)
                            .on(gross.TRANSSHIPMENT_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                                    .and(gross.UOM_ID.eq(select(UOMS.ID)
                                            .from(UOMS)
                                            .where(UOMS.CODE.eq(TON_GROSS)))))
                        .leftJoin(barrel)
                            .on(barrel.TRANSSHIPMENT_ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                                    .and(barrel.UOM_ID.eq(select(UOMS.ID)
                                            .from(UOMS)
                                            .where(UOMS.CODE.eq(BARREL)))))
                        .leftJoin(recalcParams)
                            .on(recalcParams.field(ID).eq(TRANSSHIPMENT_ACTS.ID))
                        .outerApply(tankerName)
                        .outerApply(planBatchInfo)
                        .where(buildCteCondition(searchCriteria));
    }

    private Field<String> buildOilQualityType(Select<? extends Record> planBatchInfo) {
        val isBillOfLading = TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(DISPATCH.name())
                .and(SHIPMENT_CONDITIONS.CODE.eq(SEA));

        val isCommissionPlanBatch = planBatchInfo.field(IS_COMMISSION).isTrue();
        val isAgentPlanBatch = planBatchInfo.field(IS_AGENT).isTrue();

        return when(isBillOfLading.and(isCommissionPlanBatch)
                        .and(not(isAgentPlanBatch)),
                        inline(OilQualityType.BILL_OF_LADING.name()))
                .when(not(isBillOfLading).and(isCommissionPlanBatch)
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(COMMISSION_ACCEPTANCE.name()))
                        .and(not(isAgentPlanBatch)),
                        inline(OilQualityType.ACT.name()))
                .when(isAgentPlanBatch, inline(OilQualityType.AGENT.name()));
    }

    private Select<? extends Record> buildVolumeWeightRecalcParams() {
        return select(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID.as(ID),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_WATER.name()), VALUE)).as(WATER_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_CHLORINE_SALTS.name()), VALUE)).as(CHLORINE_SALTS_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_SEDIMENTS.name()), VALUE)).as(SEDIMENTS_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_SULFUR.name()), VALUE)).as(SULFUR_MASS_PERCENTAGE),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(MASS_FRACTION_CHLORINE_SALTS_MG.name()), VALUE)).as(CHLORINE_SALTS_MASS_CONCENTRATION),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(DENSITY_20.name()), VALUE)).as(OIL_DENSITY_AT_20_DEGREES),
                max(when(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.CODE
                        .eq(DENSITY_15.name()), VALUE)).as(OIL_DENSITY_AT_15_DEGREES)
        )
                .from(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS)
                .groupBy(TRANSSHIPMENT_ACT_VOLUME_WEIGHT_RECALC_PARAMS.ACT_ID);
    }

    /**
     * Группирует данные полей ПП в рамках всего акта.<br>
     * Внешний подзапрос группирует по ХО,
     * чтобы впоследствии исключить лишние позиции с ХО отличными от комиссионной или агентской,
     * поскольку в запросе учитываются документы с любым статусом,
     * а для Черновиков у нас не применяется валидация по проверке ХО у ПП в позициях акта.
     * <br>
     * Внутренний подзапрос группирует поля ПП в рамках всего акта<br>
     * Группируемые поля:
     * <ul>
     *     <li>Тип плановой партии</li>
     *     <li>Район сбыта</li>
     *     <li>Сорт нефти</li>
     *     <li>Номер МП</li>
     *     <li>Производитель</li>
     * </ul>
     * @return Подзапрос на получение сгруппированных данных по плановым партиям в рамках акта.
     */
    private Select<? extends Record> buildPlanBatchInfo() {
        var planBatchInfo = getGroupedPlanBatchInfoWithinAct();

        val isCommissionPlanBatch = when(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.in(
                COMMISSION_OIL_WITH_TRANSPORTATION.name(), COMMISSION_OIL_WITHOUT_TRANSPORTATION.name()), true)
                .otherwise(false);
        val isAgentPlanBatch = when(BUSINESS_OPERATIONS.PLAN_BATCH_TYPE.eq(AGENT_OIL.name()), true)
                .otherwise(false);

        return select(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.as(ID),
                isCommissionPlanBatch.as(IS_COMMISSION),
                isAgentPlanBatch.as(IS_AGENT),
                planBatchInfo.field(SALES_PLACE),
                planBatchInfo.field(OIL_TYPE),
                planBatchInfo.field(ROUTE_TELEGRAM_NUMBER),
                planBatchInfo.field(PRODUCER))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .join(BUSINESS_OPERATIONS)
                    .on(BUSINESS_OPERATIONS.ID.eq(PLAN_BATCHES.BUSINESS_OPERATION_ID))
                .outerApply(planBatchInfo)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(PLAN_BATCHES.DELETED.isFalse()))
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                        IS_COMMISSION,
                        IS_AGENT,
                        planBatchInfo.field(SALES_PLACE),
                        planBatchInfo.field(OIL_TYPE),
                        planBatchInfo.field(ROUTE_TELEGRAM_NUMBER),
                        planBatchInfo.field(PRODUCER));
    }

    private Select<? extends Record> getGroupedPlanBatchInfoWithinAct() {
        return select(
                groupConcatDistinct(SALES_PLACES.NAME)
                        .separator(PRINTED_FORM_NEXT_LINE.getPattern()).as(SALES_PLACE),
                groupConcatDistinct(OIL_TYPES.NAME)
                        .separator(PRINTED_FORM_NEXT_LINE.getPattern()).as(OIL_TYPE),
                groupConcatDistinct(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER)
                        .separator(PRINTED_FORM_NEXT_LINE.getPattern()).as(ROUTE_TELEGRAM_NUMBER),
                groupConcatDistinct(COUNTERPARTIES.NAME).separator(PRINTED_FORM_NEXT_LINE.getPattern())
                        .as(PRODUCER)
        )
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.ID.eq(PLAN_BATCHES.SHIPPING_DOCUMENT_ID))
                .leftJoin(SALES_PLACES)
                    .on(SALES_PLACES.ID.eq(PLAN_BATCHES.SALES_PLACE_ID))
                .leftJoin(OIL_TYPES)
                    .on(OIL_TYPES.ID.eq(PLAN_BATCHES.OIL_TYPE_ID))
                .leftJoin(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(PLAN_BATCHES.PRODUCER_ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(PLAN_BATCHES.DELETED.isFalse()))
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID);
    }

    /**
     * Общие условия фильтрации записей.
     * <br>
     * <li>Тип груза: НЕФТЬ</li>
     * <li>Дата акта входит в указанный диапазон в
     * {@link OilQualitySearchCriteria#getSincePeriod()} и {@link OilQualitySearchCriteria#getTillPeriod()}</li>
     * <li>Акт не является сторонним коносаментом</li>
     * <li>Акт не указан ни в одной не удаленной позиции акта в качестве предыдущего плеча</li>
     */
    private Condition buildCteCondition(@NonNull OilQualitySearchCriteria searchCriteria) {
        Condition condition = noCondition();

        LocalDate dateSince = searchCriteria.getSincePeriod().atDay(1);
        LocalDate dateTill = searchCriteria.getTillPeriod().atEndOfMonth();

        condition = condition.and(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(OIL.name()))
                .and(TRANSSHIPMENT_ACTS.DATE.between(dateSince, dateTill))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse());

        if (searchCriteria.getTankerId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.eq(searchCriteria.getTankerId()));
        }

        String username = searchCriteria.getUsername();

        condition = condition.and(buildPositionsCondition(username));

        condition = condition.and(buildPlanBatchCondition(searchCriteria));

        condition = condition.and(buildUserRestrictionCondition(username,
                SHIPMENT_CONDITIONS.ID,
                UUID.class,
                UserRestrictionType.SHIPMENT_CONDITION));

        // Проверка, что документ не указан в поле Номер документа предыдущего плеча
        // не удаленной позиции не стороннего акта
        condition = condition.and(notExists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .where(TRANSSHIPMENT_ACTS.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                .and(TRANSSHIPMENT_ACT_TYPES.OUTSIDE.isFalse())
                .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())));

        return condition;
    }

    private Condition buildPositionsCondition(@NotBlank String username) {
        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID);

        condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                .and(PLAN_BATCHES.DELETED.isFalse());

        condition = condition.and(buildUserRestrictionCondition(
                        username,
                        PLAN_BATCHES.PRODUCER_ID,
                        UUID.class,
                        UserRestrictionType.PRODUCER))
                .and(permittedRouteNodeCondition(
                        username,
                        PLAN_BATCHES.DEPARTURE_POINT_ID,
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID)
                );

        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .where(condition)
        );
    }

    /**
     * Поиск по указанным фильтрам в рамках всех плановых партий,
     * чтобы иметь возможность указывать фильтры, которые относятся к разным ПП в рамках акта.
     * <br>
     * К примеру, указав в фильтрах производителя из позиции 1 и номер МП из позиции 2,
     * в результат будет возвращена запись акта.
     */
    private Condition buildPlanBatchCondition(@NonNull OilQualitySearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getSalesPlaceId() != null) {
            condition = condition.and(buildPlanBatchCondition(
                    PLAN_BATCHES.SALES_PLACE_ID.eq(searchCriteria.getSalesPlaceId())));
        }

        if (searchCriteria.getOilTypeId() != null) {
            condition = condition.and(buildPlanBatchCondition(
                    PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilTypeId())));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(buildPlanBatchCondition(
                    PLAN_BATCHES.PRODUCER_ID.eq(searchCriteria.getProducerId())));
        }

        var routeTelegramNumbers = searchCriteria.getRouteTelegramNumbers();
        if (!CollectionUtils.isEmpty(routeTelegramNumbers)) {
            val shipmentVehicleNumbers = routeTelegramNumbers
                    .stream()
                    .map(String::toLowerCase)
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(buildPlanBatchCondition(
                    lower(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER).in(shipmentVehicleNumbers)));
        }

        return condition;
    }

    private Condition buildPlanBatchCondition(@NonNull Condition filterCondition) {
        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(PLAN_BATCHES)
                    .on(PLAN_BATCHES.ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(SHIPPING_DOCUMENTS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(PLAN_BATCHES.DELETED.isFalse())
                        .and(filterCondition))
        );
    }

    private OilQualityPrintedForm convert(OilQualityPrintedForm printedForm,
                                          Map<Record, Result<Record>> entries) {
        var actsMap = printedForm.getActsMap();

        var oilQualityTypeConverter = new OilQualityTypeConverter();

        for (Map.Entry<Record, Result<Record>> entry : entries.entrySet()) {
            OilQualityType currentOilQualityType = entry.getKey().get(OIL_QUALITY_TYPE, oilQualityTypeConverter);

            if (currentOilQualityType == null) {
                continue;
            }

            var actData = entry.getValue()
                    .stream()
                    .map(this::convertDetail)
                    .collect(Collectors.toList());

            actsMap.put(currentOilQualityType, actData);
        }

        return printedForm;
    }

    private OilQualityDetailPrintedForm convertDetail(Record row) {
        return OilQualityDetailPrintedForm.builder()
                .documentNumber(row.get(DOCUMENT_NUMBER))
                .documentDate(convertToDate(row.get(DOCUMENT_DATE)))
                .salesPlace(row.get(SALES_PLACE))
                .oilType(row.get(OIL_TYPE))
                .tankerName(row.get(TANKER_NAME_ENGLISH))
                .routeTelegramNumber(row.get(ROUTE_TELEGRAM_NUMBER))
                .producer(row.get(PRODUCER))
                .grossMass(row.get(MASS_GROSS))
                .netMass(row.get(NET_MASS_IN_TONS))
                .volumeBarrels(row.get(BARREL_VOLUME))
                .waterMassPercentage(row.get(WATER_MASS_PERCENTAGE))
                .chlorineSaltsMassPercentage(row.get(CHLORINE_SALTS_MASS_PERCENTAGE))
                .sedimentsMassPercentage(row.get(SEDIMENTS_MASS_PERCENTAGE))
                .sulfurMassPercentage(row.get(SULFUR_MASS_PERCENTAGE))
                .chlorineSaltsMassConcentration(row.get(CHLORINE_SALTS_MASS_CONCENTRATION))
                .oilDensityAt20Degrees(row.get(OIL_DENSITY_AT_20_DEGREES))
                .oilDensityAt15Degrees(row.get(OIL_DENSITY_AT_15_DEGREES))
                .build();
    }
}
