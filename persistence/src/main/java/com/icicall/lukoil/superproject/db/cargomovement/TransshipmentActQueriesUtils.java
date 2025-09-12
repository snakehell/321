package com.icicall.lukoil.superproject.db.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoMovementSearchCriteria;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ChildDocumentDto;
import com.icicall.lukoil.superproject.common.web.cargomovement.ReportDataType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.JSONB;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.Table;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.Constants.HUNDRED;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.common.web.cargomovement.ActionType.COMMISSION_ACCEPTANCE;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOAD_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.cargomovement.ChildDocumentsUtils.buildChildDocumentsDataField;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildRequestStatusesCondition;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static com.icicall.lukoil.superproject.db.views.InspectorPermissionCondition.buildExistsTransshipmentInspectorPermissionCondition;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.INVENTORY_POSITION_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.when;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TransshipmentActQueriesUtils {
    static final Field<BigDecimal> VOLUME_VALUE = field("volume_value", BigDecimal.class);
    static final Field<String> PB_ROUTE_TELEGRAM_NUMBERS = field("pb_route_telegram_numbers", String.class);

    static Select<? extends Record> buildDeletionInfo() {
        return select(boolAnd(TRANSSHIPMENT_ACT_POSITIONS.DELETED)
                        .over().partitionBy(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID).as(DELETED),
                TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.as(ID))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .groupBy(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID, TRANSSHIPMENT_ACT_POSITIONS.DELETED);
    }

    static Select<? extends Record> buildDeletionInfo(@NotNull Field<UUID> actId) {
        return select(boolAnd(TRANSSHIPMENT_ACT_POSITIONS.DELETED).as(DELETED))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId));
    }

    static Select<? extends Record> buildChildDocuments(Field<UUID> actId) {
        return buildChildDocuments(actId, null);
    }

    static Select<? extends Record> buildChildDocuments(Field<UUID> actId,
                                                        Field<JSONB[]> childDocumentsDataField) {
        val nextActs = buildNextActs(actId);
        val shortageAllocations = buildShortageAllocations(actId);

        val childDocuments = select(asterisk())
                .from(nextActs)
                .unionAll(select(asterisk())
                        .from(shortageAllocations));

        Collection<Field<?>> fields = new ArrayList<>();
        fields.add(sum(childDocuments.field(VALUE)).as(VOLUME_VALUE));

        if (childDocumentsDataField != null) {
            fields.add(buildChildDocumentsDataField(childDocuments.field(ID),
                    childDocuments.field(DOCUMENT_DATE),
                    childDocuments.field(DOCUMENT_NUMBER),
                    childDocuments.field(VEHICLE_NUMBER),
                    childDocuments.field(INVENTORY_POSITION_NUMBER),
                    childDocuments.field(TYPE),
                    childDocumentsDataField));
        }

        return select(fields)
                .from(childDocuments);
    }

    private static Select<? extends Record> buildNextActs(Field<UUID> actId) {
        val nextActs = TRANSSHIPMENT_ACTS.as("next_act");
        val nextActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("next_act_positions");
        val nextActTypes = TRANSSHIPMENT_ACT_TYPES.as("next_act_types");
        val tankerName = TankerNamesView.getTankerNameByDate(nextActs.TANKER_ID, nextActs.DATE);
        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), nextActPositions.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(nextActPositions.VALUE);

        return select(convertedPositionAmount.as(VALUE),
                nextActs.ID.as(ID),
                nextActs.DATE.as(DOCUMENT_DATE),
                nextActs.NUMBER.as(DOCUMENT_NUMBER),
                coalesce(tankerName.field(TANKER_NAME_ENGLISH), nextActs.VEHICLE_NUMBER).as(VEHICLE_NUMBER),
                inline((String) null).as(INVENTORY_POSITION_NUMBER),
                inline(ChildDocumentDto.ChildDocumentType.NEXT_ACT.name()).as(TYPE))
                .from(nextActPositions)
                .join(nextActs)
                    .on(nextActPositions.ACT_ID.eq(nextActs.ID))
                .join(nextActTypes)
                    .on(nextActs.TRANSSHIPMENT_ACT_TYPE_ID.eq(nextActTypes.ID))
                .join(UOMS)
                    .on(nextActPositions.UOM_ID.eq(UOMS.ID))
                .outerApply(tankerName)
                .where(nextActPositions.PREVIOUS_ACT_ID.eq(actId)
                        .and(nextActPositions.DELETED.isFalse())
                        .and(nextActTypes.ACTION_TYPE.notEqual(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE))
                        .and(nextActTypes.ACTION_TYPE.notEqual(COMMISSION_ACCEPTANCE.name()))
                        .and(nextActTypes.OUTSIDE.isFalse()));
    }

    private static Select<? extends Record> buildShortageAllocations(Field<UUID> actId) {
        return select(SHORTAGE_ALLOCATIONS.VALUE.as(VALUE),
                INVENTORY_POSITIONS.ID.as(ID),
                INVENTORIES.DATE.as(DOCUMENT_DATE),
                INVENTORIES.NUMBER.as(DOCUMENT_NUMBER),
                inline((String) null).as(VEHICLE_NUMBER),
                INVENTORY_POSITIONS.NUMBER.as(INVENTORY_POSITION_NUMBER),
                inline(ChildDocumentDto.ChildDocumentType.SHORTAGE.name()).as(TYPE))
                .from(SHORTAGE_ALLOCATIONS)
                .join(INVENTORY_POSITIONS)
                    .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .join(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .join(TRANSSHIPMENT_ACT_POSITIONS)
                    .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(actId)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse())
                        .and(INVENTORY_POSITIONS.DELETED.isFalse()));
    }

    /**
     * Метод считает суммарное отклонение от предыдущего плеча по формуле: <b>sum(A - B)</b>.
     * <li>
     *   <b>A:</b>
     *   <ul>
     *     <li>Если поле "Номер документа предыдущего плеча" заполнено:
     *         сумма объемов не удаленных позиций, принадлежащих акту предыдущего плеча,
     *         у которых первичная отгрузка и поле "Излишек" совпадают с позицией.
     *     </li>
     *     <li>Если поле "Номер документа предыдущего плеча" не заполнено, и заполнено поле "Отгрузка":
     *         используется значение "Масса нетто, т" первичной отгрузки.
     *     </li>
     *     <li>Если поле "Номер документа предыдущего плеча" не заполнено, и заполнено поле "Излишек":
     *         используется значение "Количество, т" позиции акта инвентаризации.
     *     </li>
     *     <li>Если все три поля пустые:
     *         используется значение "Масса нетто, т" позиции.
     *     </li>
     *   </ul>
     * </li>
     * <li>
     *   <b>B:</b> "Масса нетто, т" позиции.
     * </li>
     */
    static Select<? extends Record> buildPreviousShoulderDeviation() {
        val prevActPositions = TRANSSHIPMENT_ACT_POSITIONS.as("prev_act_positions");

        Field<BigDecimal> previousShoulderValue = when(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNotNull(),
                select(sum(prevActPositions.VALUE))
                        .from(prevActPositions)
                        .where(prevActPositions.DELETED.isFalse()
                                .and(prevActPositions.ACT_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID))
                                .and(prevActPositions.SHIPMENT_ID
                                        .isNotDistinctFrom(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID))
                                .and(prevActPositions.INVENTORY_POSITION_ID
                                        .isNotDistinctFrom(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID))))
                .when(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.isNotNull(),
                        SHIPMENTS.WEIGHT)
                .when(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNotNull(),
                        INVENTORY_POSITIONS.QUANTITY)
                .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);

        return select(when(TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                        .and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())),
                        sum(previousShoulderValue.subtract(TRANSSHIPMENT_ACT_POSITIONS.VALUE)))
                .otherwise(BigDecimal.ZERO).as(VALUE))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()));
    }

    static Condition buildCondition(CargoMovementSearchCriteria searchCriteria,
                                    Table<? extends Record> inspectorPermissions,
                                    Table<? extends Record> availableMtrClasses,
                                    Field<String> defaultStatus,
                                    Field<String> currentRequestStatus,
                                    Field<String> additionalDocumentsTransferStatus,
                                    Field<Boolean> deleted,
                                    Field<String> marketInfo,
                                    Field<BigDecimal> actVolume,
                                    Field<BigDecimal> shippedVolume) {

        Condition condition = buildReportDataTypeCondition(searchCriteria.getReportDataType());

        if (searchCriteria.getUserCompanyId() != null) {
            condition = condition.and(buildExistsTransshipmentInspectorPermissionCondition(
                    inspectorPermissions,
                    searchCriteria.getCargoType(),
                    TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID,
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    buildProducerCondition(),
                    buildContractCondition(deleted)));
        }

        if (searchCriteria.getCargoType() != null) {
            condition =
                    condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getCargoType() == CargoType.OIL_PRODUCT) {
            val mtrRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    UUID.class,
                    UserRestrictionType.PRODUCT);

            condition = condition.and(mtrRestriction);
        }

        if (searchCriteria.getSalesMarket() != null) {
            condition = condition.and(marketInfo.contains(searchCriteria.getSalesMarket().name()));
        }

        if (searchCriteria.getMtrNode() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(searchCriteria.getMtrNode().getId()));
        }

        if (searchCriteria.getShipmentCondition() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(searchCriteria.getShipmentCondition().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.in(searchCriteria.getTankerIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVehicleNumbers())) {
            val vehicleNumbers = searchCriteria.getVehicleNumbers()
                    .stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(
                    lower(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER).in(vehicleNumbers));
        }

        if (searchCriteria.getOperation() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.OPERATION.eq(searchCriteria.getOperation().name()));
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getTillDate()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            val idsFilter = searchCriteria.getIds();
            if (idsFilter.size() == 1) {
                val idTemplate = QueryUtils.getPatternToLikeCondition(idsFilter.get(0).trim());
                condition = condition.and(TRANSSHIPMENT_ACTS.ID.cast(String.class).likeIgnoreCase(idTemplate));
            } else {
                val ids = idsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(TRANSSHIPMENT_ACTS.ID.cast(String.class).in(ids));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDocumentNumbers())) {
            val documentNumbersFilter = searchCriteria.getDocumentNumbers();

            if (documentNumbersFilter.size() == 1) {
                val documentNumberTemplate = QueryUtils.getPatternToLikeCondition(documentNumbersFilter.get(0).trim());
                condition = condition.and(TRANSSHIPMENT_ACTS.NUMBER.likeIgnoreCase(documentNumberTemplate));
            } else {
                val documentNumbers = documentNumbersFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(TRANSSHIPMENT_ACTS.NUMBER).in(documentNumbers));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getSalesOrderNumbers())) {
            val salesOrderNumberFilter = searchCriteria.getSalesOrderNumbers();

            if (salesOrderNumberFilter.size() == 1) {
                val salesOrderNumberTemplate = QueryUtils
                        .getPatternToLikeCondition(salesOrderNumberFilter.get(0).trim());
                condition = condition.and(CONTRACTS.FULL_NUMBER.likeIgnoreCase(salesOrderNumberTemplate)
                        .or(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(salesOrderNumberTemplate)));
            } else {
                val salesOrderNumber = salesOrderNumberFilter.stream()
                        .map(number -> number.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(CONTRACTS.FULL_NUMBER).in(salesOrderNumber)
                        .or(lower(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER).in(salesOrderNumber)));
            }
        }

        if (searchCriteria.getOperationPoint() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getOperationPoint().getId()));
        }

        if (searchCriteria.getDestinationPoint() != null) {
            condition = condition.and(
                    TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID.eq(searchCriteria.getDestinationPoint().getId()));
        }

        List<TransshipmentActTypeDto> transshipmentActTypeCriteria = searchCriteria.getTransshipmentActTypes();
        if (!CollectionUtils.isEmpty(transshipmentActTypeCriteria)) {
            List<UUID> transshipmentActTypes = transshipmentActTypeCriteria.stream()
                    .map(TransshipmentActTypeDto::getId)
                    .collect(Collectors.toList());

            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.in(transshipmentActTypes));
        }

        var transferStatusesCriteria = searchCriteria.getTransferStatuses();
        if (!CollectionUtils.isEmpty(transferStatusesCriteria)) {
            condition = condition.and(buildRequestStatusesCondition(coalesce(currentRequestStatus, defaultStatus),
                    transferStatusesCriteria));
        }

        var additionalDocumentTransferStatusesCriteria = searchCriteria.getAdditionalDocumentTransferStatuses();
        if (!CollectionUtils.isEmpty(additionalDocumentTransferStatusesCriteria)) {
            condition = condition.and(buildRequestStatusesCondition(additionalDocumentsTransferStatus,
                    additionalDocumentTransferStatusesCriteria));
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(deleted.eq(false));
        }

        if (searchCriteria.getApprovalStatus() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS
                    .eq(searchCriteria.getApprovalStatus().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentStatuses())
                && searchCriteria.getShipmentStatuses().size() == 1) {
            condition = condition.and(buildShipmentStatusesCondition(searchCriteria.getShipmentStatuses()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTransshipmentStatuses())) {
            condition = condition.and(buildTransshipmentStatusesCondition(searchCriteria));
        }

        if (searchCriteria.getWithDeviations() != null) {
            condition = condition.and(searchCriteria.getWithDeviations()
                    ? actVolume.ne(shippedVolume)
                    : actVolume.eq(shippedVolume));
        }

        condition = condition.and(addPositionCondition(searchCriteria, deleted));

        return condition;
    }

    private static Condition buildReportDataTypeCondition(ReportDataType reportDataType) {
        if (reportDataType == ReportDataType.RECEIPT_TRANSSHIPMENT) {
            return TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name());
        } else if (reportDataType == ReportDataType.TRANSSHIPMENT) {
            return TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.notEqual(ActionType.RECEIPT.name());
        }

        return noCondition();
    }

    private static Condition buildShipmentStatusesCondition(List<ShipmentStatus> shipmentStatuses) {
        if (shipmentStatuses.contains(ShipmentStatus.ACCEPTED)) {
            return VOLUME_VALUE.isNotNull();
        } else if (shipmentStatuses.contains(ShipmentStatus.ON_THE_WAY)) {
            return VOLUME_VALUE.isNull();
        }

        return noCondition();
    }

    /**
     * Данный метод сравнивает массу самого акта(actVolume), а также сумму масс позиций актов следующего
     * плеча(nextPositionsVolume).
     *     Акт считается отгруженным полностью(TransshipmentStatus.COMPLETELY), если данные массы равны;
     *     Акт считается отгруженным частично(TransshipmentStatus.PARTLY),
     * если масса позиций больше нуля и меньше, чем масса акта;
     *     Акт считается не отгруженным(TransshipmentStatus.NOT_TRANSSHIPPED),
     * если масса позиций отсутсвует или равна нулю.
     */
    private static Condition buildTransshipmentStatusesCondition(CargoMovementSearchCriteria searchCriteria) {
        List<TransshipmentStatus> transshipmentStatuses = searchCriteria.getTransshipmentStatuses();
        Condition condition = noCondition();

        Field<BigDecimal> actVolume = coalesce(
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACTS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACTS.VALUE), BigDecimal.ZERO);

        Field<BigDecimal> nextPositionsVolume = coalesce(VOLUME_VALUE, BigDecimal.ZERO);

        if (transshipmentStatuses.contains(TransshipmentStatus.COMPLETELY)) {
            condition = condition.or(nextPositionsVolume.eq(actVolume));
        }

        if (transshipmentStatuses.contains(TransshipmentStatus.PARTLY)) {
            condition = condition.or(
                    nextPositionsVolume.gt(BigDecimal.ZERO).and(nextPositionsVolume.lt(actVolume)));
        }

        if (transshipmentStatuses.contains(TransshipmentStatus.NOT_TRANSSHIPPED)) {
            condition = condition.or(
                    nextPositionsVolume.eq(BigDecimal.ZERO));
        }

        return condition;
    }

    private static Condition addPositionCondition(CargoMovementSearchCriteria searchCriteria,
                                                  Field<Boolean> deleted) {

        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                .and(buildProducerSalesPlaceRestriction(searchCriteria.getUsername(),
                        coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID),
                        PLAN_BATCHES.SALES_PLACE_ID));

        val previousAct = TRANSSHIPMENT_ACTS.as("previous_act");
        condition = condition.and(permittedRouteNodeCondition(
                searchCriteria.getUsername(),
                coalesce(previousAct.TRANSSHIPMENT_POINT_ID,
                        SHIPMENTS.DEPARTURE_STATION_ID,
                        PLAN_BATCHES.DEPARTURE_POINT_ID,
                        INVENTORIES.TRANSSHIPMENT_POINT_ID),
                TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID
                ));

        if (searchCriteria.getOilType() != null) {
            condition = condition.and(PLAN_BATCHES.OIL_TYPE_ID.eq(searchCriteria.getOilType().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getManufacturerIds())) {
            condition = condition.and(
                    coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID)
                            .in(searchCriteria.getManufacturerIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())) {
            val routeTelegramsFilter = searchCriteria.getRouteTelegrams();
            if (routeTelegramsFilter.size() == 1) {
                val routeTelegramTemplate = QueryUtils.getPatternToLikeCondition(routeTelegramsFilter.get(0).trim());
                condition = condition.and(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.likeIgnoreCase(routeTelegramTemplate)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                .or(deleted.eq(true))));
            } else {
                val routeTelegrams = routeTelegramsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());

                condition = condition.and(lower(SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER).in(routeTelegrams)
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                                .or(deleted.eq(true))));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentDocumentNumbers())) {
            val shipmentDocumentNumbersFilter = searchCriteria.getShipmentDocumentNumbers();

            if (shipmentDocumentNumbersFilter.size() == 1) {
                val shipmentDocumentNumberTemplate =
                        QueryUtils.getPatternToLikeCondition(shipmentDocumentNumbersFilter.get(0).trim());
                condition = condition.and(SHIPMENTS.WAYBILL_NUMBER.likeIgnoreCase(shipmentDocumentNumberTemplate));
            } else {
                val shipmentDocumentNumbers = shipmentDocumentNumbersFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(SHIPMENTS.WAYBILL_NUMBER).in(shipmentDocumentNumbers));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentVehicleNumbers())) {
            val shipmentVehicleNumbers = searchCriteria.getShipmentVehicleNumbers()
                    .stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());

            condition = condition.and(lower(SHIPMENTS.VEHICLE_NUMBER).in(shipmentVehicleNumbers));
        }

        if (searchCriteria.getDeparturePoint() != null) {
            condition = condition.and(
                    coalesce(previousAct.TRANSSHIPMENT_POINT_ID,
                            SHIPMENTS.DEPARTURE_STATION_ID,
                            PLAN_BATCHES.DEPARTURE_POINT_ID,
                            INVENTORIES.TRANSSHIPMENT_POINT_ID)
                            .eq(searchCriteria.getDeparturePoint().getId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getPlanBatches())) {
            val planBatchesFilter = searchCriteria.getPlanBatches();
            if (planBatchesFilter.size() == 1) {
                val planBatchTemplate = QueryUtils.getPatternToLikeCondition(planBatchesFilter.get(0).trim());
                condition = condition.and(PLAN_BATCHES.ID.cast(String.class)
                        .like(planBatchTemplate));
            } else {
                val planBatches = planBatchesFilter.stream()
                        .map(String::trim)
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(PLAN_BATCHES.ID.cast(String.class).in(planBatches));
            }
        }

        if (StringUtils.hasText(searchCriteria.getNominationPosition())) {
            condition = condition.and(TANKERLOADS.LOADING_ORDER_POSITION
                            .equalIgnoreCase(searchCriteria.getNominationPosition()))
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                            .or(deleted.eq(true)));
        }

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            val customsCargoDeclarationTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomsCargoDeclaration().trim());

            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION
                    .likeIgnoreCase(customsCargoDeclarationTemplate));
        }

        if (searchCriteria.getShipmentDateSince() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.ge(searchCriteria.getShipmentDateSince()));
        }

        if (searchCriteria.getShipmentDateTill() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.le(searchCriteria.getShipmentDateTill()));
        }

        if (searchCriteria.getContractNumberTemplate() != null) {
            val contractPattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getContractNumberTemplate());
            condition = condition.and(SHIPMENTS.CONTRACT_NUMBER.likeIgnoreCase(contractPattern)
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                            .or(deleted.eq(true))));
        }

        val salesContracts = CONTRACTS.as("sales_contracts");
        if (searchCriteria.getSalesContractNumberTemplate() != null) {
            val salesContractPattern = QueryUtils.getPatternToLikeCondition(
                    searchCriteria.getSalesContractNumberTemplate());

            condition = condition.and(getContractNumberField(salesContracts).likeIgnoreCase(salesContractPattern)
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                            .or(deleted.eq(true))));
        }

        val purchaseContracts = CONTRACTS.as("purchase_contracts");
        if (searchCriteria.getPurchaseContractNumberTemplate() != null) {
            val purchaseContractPattern = QueryUtils.getPatternToLikeCondition(
                    searchCriteria.getPurchaseContractNumberTemplate());

            condition = condition.and(getContractNumberField(purchaseContracts).likeIgnoreCase(purchaseContractPattern)
                    .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                            .or(deleted.eq(true))));
        }

        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(previousAct)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousAct.ID))
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORIES.ID.eq(INVENTORY_POSITIONS.INVENTORY_ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                .leftJoin(salesContracts)
                    .on(PLAN_BATCHES.SALES_CONTRACT_ID.eq(salesContracts.ID))
                .leftJoin(purchaseContracts)
                    .on(PLAN_BATCHES.PURCHASE_CONTRACT_ID.eq(purchaseContracts.ID))
                .leftJoin(TANKERLOAD_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.TANKERLOAD_POSITION_ID.eq(TANKERLOAD_POSITIONS.ID))
                .leftJoin(TANKERLOADS)
                    .on(TANKERLOADS.ID.eq(TANKERLOAD_POSITIONS.TANKERLOAD_ID))
                .where(condition));
    }

    /**
     * Метод считает процент отклонения при сливе по формуле: 100% * (Отклонение при сливе / Масса нетто документа)
     * с округлением до двух знаков после запятой.
     * @param  drainDeviation Остаток доступный к распределению
     * @param  volume Масса нетто документа отгрузки
     * @return Процент отклонения
     */
    public static BigDecimal calculateDrainDeviationPercent(BigDecimal drainDeviation, BigDecimal volume) {
        if (!BigDecimalUtils.isNullOrZero(volume)) {
            return HUNDRED.multiply(BigDecimalUtils.divide(drainDeviation, volume, 4));
        }
        return null;
    }

    private static Function<Field<UUID>, Condition> buildProducerCondition() {
        return producerId -> exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID)
                                .eq(producerId))));
    }

    private static Function<Field<String>, Condition> buildContractCondition(Field<Boolean> deleted) {
        return contractNumber -> exists(selectOne()
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .where(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID)
                        .and(SHIPMENTS.CONTRACT_NUMBER.eq(contractNumber)))
                        .and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                            .or(deleted.eq(true))));
    }
}
