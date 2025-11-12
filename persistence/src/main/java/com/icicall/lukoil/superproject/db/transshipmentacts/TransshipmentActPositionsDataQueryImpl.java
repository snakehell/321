package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActPositionsDataQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.inventories.InventoryPositionDataDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDataDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.NameHolder;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.KG;
import static com.icicall.lukoil.superproject.common.KsssCodeConstants.Uom.TON;
import static com.icicall.lukoil.superproject.common.utils.UomUtils.getConversionRate;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.Tables.UOMS;
import static com.icicall.lukoil.superproject.db.tables.InventoryPositions.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.POSITION_REMAINS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildRemainsField;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildRemainsInfo;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildShippedVolume;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_NODE_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.views.ProducerSalesPlaceRestrictionConditionBuilder.buildProducerSalesPlaceRestriction;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodeCondition;
import static com.icicall.lukoil.superproject.db.views.RouteNodesViews.getRouteNodesAvailableInTransportHub;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.when;
import static org.jooq.impl.DSL.withRecursive;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActPositionsDataQueryImpl implements TransshipmentActPositionsDataQuery {

    Jooq jooq;

    @Override
    public List<TransshipmentActPositionDataDto> perform(
            @NonNull TransshipmentActPositionSearchCriteria searchCriteria) {

        val previousActs = TRANSSHIPMENT_ACTS.as("previous_acts");

        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val shipmentTankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);
        val shipped = buildShippedVolume(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID);
        val remainsInfo = buildRemainsInfo(TRANSSHIPMENT_ACT_POSITIONS.ID,
                TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                shipped.field(VALUE),
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID);

        val convertedPositionAmount =
                when(UOMS.CODE.eq(KG), TRANSSHIPMENT_ACT_POSITIONS.VALUE.multiply(getConversionRate(KG, TON)))
                        .otherwise(TRANSSHIPMENT_ACT_POSITIONS.VALUE);
        val remainsField = buildRemainsField(shipped.field(VALUE), remainsInfo.field(POSITION_REMAINS));

        val query = jooq.create()
                .withRecursive(availableMtrClasses)
                .select(TRANSSHIPMENT_ACT_POSITIONS.ID,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ENGLISH_NAME,
                        coalesce(shipmentTankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER)
                                .as(VEHICLE_NUMBER),
                        SHIPMENTS.WAYBILL_NUMBER,
                        SHIPMENTS.SHIPMENT_DATE,
                        INVENTORIES.NUMBER,
                        INVENTORIES.DATE,
                        INVENTORY_POSITIONS.NUMBER,
                        TRANSSHIPMENT_ACTS.NUMBER,
                        convertedPositionAmount.as(VALUE),
                        remainsField.as(POSITION_REMAINS))
                .from(TRANSSHIPMENT_ACT_POSITIONS)
                .join(UOMS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.UOM_ID.eq(UOMS.ID))
                .join(TRANSSHIPMENT_ACTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                .join(TRANSSHIPMENT_ACT_TYPES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(TRANSSHIPMENT_ACTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(availableMtrClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE.eq(availableMtrClasses.field(CODE)))
                .join(ROUTE_NODES)
                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID.eq(ROUTE_NODES.ID))
                .leftJoin(SHIPMENTS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                .leftJoin(COUNTERPARTIES)
                    .on(coalesce(SHIPMENTS.REFINERY_ID, PLAN_BATCHES.PRODUCER_ID, INVENTORY_POSITIONS.REFINERY_ID)
                        .eq(COUNTERPARTIES.ID))
                .leftJoin(previousActs)
                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(previousActs.ID))
                .outerApply(shipmentTankerName)
                .outerApply(shipped)
                .outerApply(remainsInfo)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        previousActs.TRANSSHIPMENT_POINT_ID,
                        remainsField));

        return query.fetch(this::convert);
    }

    private static Condition buildCondition(@NonNull TransshipmentActPositionSearchCriteria searchCriteria,
                                            @NonNull Table<? extends Record> availableMtrClasses,
                                            Field<UUID> previousTransshipmentPoint,
                                            Field<BigDecimal> remainsField) {

        Condition condition = TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse()
                .and(remainsField.gt(BigDecimal.ZERO)
                        .or(remainsField.isNull()));

        if (searchCriteria.isRestricted()) {
            val producerSalesPlaceRestriction = buildProducerSalesPlaceRestriction(
                    searchCriteria.getUsername(),
                    COUNTERPARTIES.ID,
                    PLAN_BATCHES.SALES_PLACE_ID);

            val routeNodeRestriction = condition = condition.and(permittedRouteNodeCondition(
                    searchCriteria.getUsername(),
                    coalesce(previousTransshipmentPoint,
                            SHIPMENTS.DEPARTURE_STATION_ID,
                            PLAN_BATCHES.DEPARTURE_POINT_ID,
                            INVENTORIES.TRANSSHIPMENT_POINT_ID),
                    TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID
            ));

            condition = condition
                    .and(producerSalesPlaceRestriction)
                    .and(routeNodeRestriction);
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getTillDate()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID.eq(
                    searchCriteria.getShipmentConditionId()));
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

        List<UUID> actTypeIds = searchCriteria.getActTypeIds();
        if (!CollectionUtils.isEmpty(actTypeIds)) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.in(actTypeIds));
        }

        if (searchCriteria.getProducerId() != null) {
            condition = condition.and(COUNTERPARTIES.ID.eq(searchCriteria.getProducerId()));
        }

        if (StringUtils.hasText(searchCriteria.getProducerName())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getProducerName());

            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(template)
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(template))
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(template))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(template)));
        }

        if (searchCriteria.getShipmentDateSince() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.ge(searchCriteria.getShipmentDateSince()));
        }

        if (searchCriteria.getShipmentDateTill() != null) {
            condition = condition.and(SHIPMENTS.SHIPMENT_DATE.le(searchCriteria.getShipmentDateTill()));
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

        if (searchCriteria.getProductId() != null) {
            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.ID.eq(searchCriteria.getProductId()));
        }

        if (StringUtils.hasText(searchCriteria.getProductName())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getProductName());
            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.NAME.likeIgnoreCase(pattern)
                    .or(MATERIAL_TECHNICAL_RESOURCES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getCargoType() == CargoType.OIL_PRODUCT) {
            val mtrRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    MATERIAL_TECHNICAL_RESOURCES.ID,
                    UUID.class,
                    UserRestrictionType.PRODUCT);

            condition = condition.and(mtrRestriction);
        }

        if (StringUtils.hasText(searchCriteria.getContractNumber())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getContractNumber());
            condition = condition.and(SHIPMENTS.CONTRACT_NUMBER.likeIgnoreCase(pattern));
        }

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            val customsCargoDeclarationTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomsCargoDeclaration().trim());

            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION
                    .likeIgnoreCase(customsCargoDeclarationTemplate));
        }

        if (searchCriteria.getOperationPointId() != null
                && searchCriteria.getCargoType() != null) {

            val availableRouteNodes = getRouteNodesAvailableInTransportHub(
                    searchCriteria.getOperationPointId(), searchCriteria.getCargoType());
            val acts = TRANSSHIPMENT_ACTS.as("acts");

            condition = condition.and(exists(
                    withRecursive(availableRouteNodes)
                            .selectOne()
                            .from(acts)
                            .join(availableRouteNodes)
                                .on(availableRouteNodes.field(ROUTE_NODE_ID).eq(acts.TRANSSHIPMENT_POINT_ID))
                            .where(acts.ID.eq(TRANSSHIPMENT_ACTS.ID))));
        }

        if (StringUtils.hasText(searchCriteria.getOperationPointName())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getOperationPointName());
            condition = condition.and(ROUTE_NODES.NAME.likeIgnoreCase(pattern)
                    .or(ROUTE_NODES.KNOTE.likeIgnoreCase(pattern)));
        }

        return condition;
    }

    private TransshipmentActPositionDataDto convert(Record r) {
        InventoryPositionDataDto inventoryPositionData = null;
        if (r.get(INVENTORIES.NUMBER) != null) {
            inventoryPositionData = InventoryPositionDataDto.builder()
                    .inventoryNumber(r.get(INVENTORIES.NUMBER))
                    .inventoryDate(r.get(INVENTORIES.DATE))
                    .positionNumber(r.get(INVENTORY_POSITIONS.NUMBER))
                    .build();
        }

        return TransshipmentActPositionDataDto.builder()
                .id(r.get(TRANSSHIPMENT_ACT_POSITIONS.ID))
                .producer(new NameHolder(r.get(COUNTERPARTIES.NAME), r.get(COUNTERPARTIES.ENGLISH_NAME)))
                .vehicleNumber(r.get(VEHICLE_NUMBER))
                .waybillNumber(r.get(SHIPMENTS.WAYBILL_NUMBER))
                .shipmentDate(r.get(SHIPMENTS.SHIPMENT_DATE))
                .inventoryPositionData(inventoryPositionData)
                .documentNumber(r.get(TRANSSHIPMENT_ACTS.NUMBER))
                .value(r.get(VALUE))
                .deviationOrRemainder(r.get(POSITION_REMAINS))
                .build();
    }
}
