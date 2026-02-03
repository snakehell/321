package com.icicall.lukoil.superproject.db.supplychains;

import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.cargomovement.ShipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.TransshipmentStatus;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainsSearchCriteria;
import com.icicall.lukoil.superproject.db.tables.Contracts;
import com.icicall.lukoil.superproject.db.tables.Counterparties;
import com.icicall.lukoil.superproject.db.tables.Inventories;
import com.icicall.lukoil.superproject.db.tables.InventoryPositions;
import com.icicall.lukoil.superproject.db.tables.MaterialTechnicalResources;
import com.icicall.lukoil.superproject.db.tables.RouteNodes;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Record1;
import org.jooq.Select;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType.INVENTORY_ACT;
import static com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType.SHIPMENT;
import static com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType.TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.db.Constants.DEFAULT_SHOULDER_NUMBER;
import static com.icicall.lukoil.superproject.db.Constants.DEFAULT_STEP;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildAdditionalDocumentsRequestStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildDefaultTransferStatusValues;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildRequestStatusesCondition;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.getAdditionalDocumentsTransferStatusField;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.POSITION_REMAINS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildDeviationOrRemainderField;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildRemainsInfo;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildShippedVolume;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DEVIATION_OR_REMAINDER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_TELEGRAM_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.castNull;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.concat;
import static org.jooq.impl.DSL.falseCondition;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.groupConcatDistinct;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.lower;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.rowNumber;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;
import static org.jooq.impl.DSL.sum;
import static org.jooq.impl.DSL.trueCondition;
import static org.jooq.impl.DSL.when;
import static org.jooq.impl.DSL.with;
import static org.jooq.impl.DSL.withRecursive;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class SupplyChainsInfoView {

    static final Field<UUID> SHIPMENT_ID = field("shipment_id", UUID.class);
    static final Field<UUID> INVENTORY_POSITION_ID = field("inventory_position_id", UUID.class);
    static final Field<String> CHAIN_GROUP_NUMBER = field("chain_group_number", String.class);
    static final Field<String> CHAIN_GROUP_DOC_NUMBER = field("chain_group_doc_number", String.class);
    static final Field<LocalDate> CHAIN_GROUP_DOC_DATE = field("chain_group_doc_date", LocalDate.class);
    static final Field<Integer> PLAN_BATCH_ID = field("plan_batch_id", Integer.class);
    static final Field<UUID> MTR_ID = field("mtr_id", UUID.class);
    static final Field<String> MTR_NAME = field("mtr_name", String.class);
    static final Field<String> CONTRACT = field("contract", String.class);
    static final Field<String> REFINERY_NAME = field("refinery_name", String.class);
    static final Field<UUID> ACT_ID = field("act_id", UUID.class);
    static final Field<UUID> PREV_ACT_ID = field("prev_act_id", UUID.class);
    static final Field<String> DOC_VEHICLE_NUMBER = field("doc_vehicle_number", String.class);
    static final Field<String> CUSTOM_CARGO_DECLARATION = field("custom_cargo_declaration", String.class);
    static final Field<UUID> OPERATION_POINT_ID = field("operation_point_id", UUID.class);
    static final Field<String> OPERATION_POINT_NAME = field("operation_point_name", String.class);
    static final Field<UUID> DESTINATION_POINT_ID = field("destination_point_id", UUID.class);
    static final Field<String> DESTINATION_POINT_NAME = field("destination_point_name", String.class);
    static final Field<String> TRANSFER_STATUS = field("transfer_status", String.class);
    static final Field<String> APPROVAL_STATUS = field("approval_status", String.class);
    static final Field<String> TYPE_NAME = field("type_name", String.class);
    static final Field<String> ACTION_TYPE = field("action_type", String.class);
    static final Field<Integer> SHOULDER_NUMBER = field("shoulder_number", Integer.class);
    static final Field<Integer> STEP = field("step", Integer.class);
    static final Field<Integer> GROUP_NUMBER = field("group_number", Integer.class);
    static final Field<Integer> MAX_SHOULDER_NUMBER = field("max_shoulder_number", Integer.class);
    static final Field<String> SHOULDER_NUMBER_STRING = field("shoulder_number_string", String.class);
    static final Field<String> PREVIOUS_DOCUMENT_NUMBER = field("previous_document_number", String.class);
    static final Field<LocalDate> PREVIOUS_DOCUMENT_DATE = field("previous_document_date", LocalDate.class);
    static final Field<String> PREV_NUMBER = field("prev_number", String.class);
    static final Field<LocalDate> PREV_DATE = field("prev_date", LocalDate.class);
    static final Field<Boolean> ADDITIONAL = field("additional", Boolean.class);
    static final Field<UUID> ACT_SALES_ORDER_ID = field("act_sales_order_id", UUID.class);
    static final Field<UUID> ACT_SALES_ORDER_POSITION_ID = field("act_sales_order_position_id", UUID.class);
    static final Field<Integer> SC_TANKER_ID = field("sc_tanker_id", Integer.class);
    static final Field<UUID> SHORTAGE_ID = field("shortage_id", UUID.class);
    static final Field<UUID> INVENTORY_ID = field("inventory_id", UUID.class);
    static final Field<UUID> SHORTAGE_INVENTORY_POSITION_ID = field("shortage_inventory_position_id", UUID.class);
    static final MaterialTechnicalResources INV_MTR = MATERIAL_TECHNICAL_RESOURCES.as("inv_mtr");
    static final RouteNodes OPERATION_POINT = ROUTE_NODES.as("operation_point");
    static final RouteNodes DESTINATION_POINT = ROUTE_NODES.as("destination_point");
    static final RouteNodes INV_OPERATION_POINT = ROUTE_NODES.as("inv_operation_point");
    static final Counterparties SH_REFINERY = COUNTERPARTIES.as("sh_refinery");
    static final Counterparties INV_REFINERY = COUNTERPARTIES.as("inv_refinery");
    static final Contracts SALES_ORDER = CONTRACTS.as("sales_order");
    static final Inventories SHORTAGE_INV = INVENTORIES.as("shortage_inv");
    static final InventoryPositions SHORTAGE_INV_POS = INVENTORY_POSITIONS.as("shortage_inv_pos");

    /**
     * CTE, формирующее отфильтрованные позиции актов, для которых нужно построить цепочки.
     */
    static CommonTableExpression<? extends Record> buildBasePositions(
            @NonNull SupplyChainsSearchCriteria searchCriteria) {

        val currentRequestStatus = buildCurrentRequestStatus(TRANSSHIPMENT_ACTS.ID.cast(String.class),
                TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACTS);
        val defaultStatusValues = buildDefaultTransferStatusValues();
        val additionalDocumentsRequestStatus = buildAdditionalDocumentsRequestStatus(TRANSSHIPMENT_ACTS.ID,
                TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION)
                .asTable("additional_documents_transfer_status");
        val additionalDocumentsTransferStatusField =
                getAdditionalDocumentsTransferStatusField(additionalDocumentsRequestStatus);

        val shipped = buildShippedVolume(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID);
        val remainsInfo = buildRemainsInfo(TRANSSHIPMENT_ACT_POSITIONS.ID,
                TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                shipped.field(VALUE),
                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID);

        val deviationOrRemainder = buildDeviationOrRemainderField(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                shipped.field(VALUE),
                remainsInfo.field(POSITION_REMAINS));

        final String basePositions = "base_positions";
        return name(basePositions)
                .as(select(TRANSSHIPMENT_ACT_POSITIONS.ID.as(POSITION_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.as(ACT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.as(PREV_ACT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.as(INVENTORY_POSITION_ID))
                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                        .join(TRANSSHIPMENT_ACTS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                        .join(TRANSSHIPMENT_ACT_TYPES)
                            .on(TRANSSHIPMENT_ACT_TYPES.ID.eq(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID))
                        .join(defaultStatusValues)
                        .on((defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.eq(ApprovalStatus.DRAFT.name())))
                                .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                        .and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS.notEqual(ApprovalStatus.DRAFT.name()))))
                        .leftJoin(SHIPMENTS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.eq(SHIPMENTS.ID))
                        .leftJoin(INVENTORY_POSITIONS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                        .leftJoin(CONTRACTS)
                            .on(INVENTORY_POSITIONS.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                        .leftJoin(PLAN_BATCHES)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.eq(PLAN_BATCHES.ID))
                        .leftJoin(SHIPPING_DOCUMENTS)
                            .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
                        .leftJoin(SALES_ORDER)
                            .on(TRANSSHIPMENT_ACTS.SALES_ORDER_ID.eq(SALES_ORDER.ID))
                        .outerApply(currentRequestStatus)
                        .outerApply(additionalDocumentsRequestStatus)
                        .outerApply(shipped)
                        .outerApply(remainsInfo)
                        .where(buildBasedPositionsCondition(searchCriteria,
                                defaultStatusValues.field(STATUS),
                                currentRequestStatus.field(STATUS),
                                additionalDocumentsTransferStatusField,
                                deviationOrRemainder,
                                shipped.field(VALUE))));
    }

    private static Condition buildBasedPositionsCondition(@NonNull SupplyChainsSearchCriteria searchCriteria,
                                                          Field<String> defaultStatus,
                                                          Field<String> currentRequestStatus,
                                                          Field<String> additionalDocumentsTransferStatus,
                                                          Field<BigDecimal> deviationOrRemainder,
                                                          Field<BigDecimal> shipped) {

        Condition shipmentsWithFilledRouteNodesCondition = SHIPMENTS.ID.isNull()
                .or(SHIPMENTS.DESTINATION_STATION_ID.isNotNull()
                        .and(SHIPMENTS.DEPARTURE_STATION_ID.isNotNull()));

        Condition condition = TRANSSHIPMENT_ACTS.CARGO_TYPE.eq(CargoType.OIL_PRODUCT.name())
                .and(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.isNotNull()
                        .or(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.isNotNull()))
                .and(shipmentsWithFilledRouteNodesCondition)
                .and(buildChainLinkTypesCondition(searchCriteria.getDocumentTypes(), TRANSSHIPMENT_ACT));

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DATE.le(searchCriteria.getTillDate()));
        }

        if (StringUtils.hasText(searchCriteria.getContractNumberTemplate())) {
            val contractNumberTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getContractNumberTemplate());

            condition = condition.and(SHIPMENTS.CONTRACT_NUMBER.likeIgnoreCase(contractNumberTemplate)
                    .or(CONTRACTS.FULL_NUMBER.likeIgnoreCase(contractNumberTemplate)));
        }

        if (searchCriteria.getMtrId() != null) {
            condition = condition.and(SHIPMENTS.MATERIAL_ID.eq(searchCriteria.getMtrId()))
                    .or(INVENTORY_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getManufacturerIds())) {
            condition = condition.and(SHIPMENTS.REFINERY_ID.in(searchCriteria.getManufacturerIds())
                    .or(INVENTORY_POSITIONS.REFINERY_ID.in(searchCriteria.getManufacturerIds())));
        }

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            val customsCargoDeclarationTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomsCargoDeclaration().trim());

            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION
                    .likeIgnoreCase(customsCargoDeclarationTemplate));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())) {
            condition = condition.and(buildRouteTelegramsCondition(searchCriteria.getRouteTelegrams(),
                    SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER));
        }

        if (searchCriteria.getWithDeviations() != null) {
            condition = condition.and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())
                    .or(buildDeviationsCondition(searchCriteria.getWithDeviations(), deviationOrRemainder)));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDocumentNumbers())) {
            condition = condition.and(buildDocumentNumberCondition(searchCriteria.getDocumentNumbers(),
                    TRANSSHIPMENT_ACTS.NUMBER));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID
                    .eq(searchCriteria.getShipmentConditionId()));
        }

        List<TransshipmentActTypeDto> transshipmentActTypeCriteria = searchCriteria.getTransshipmentActTypes();
        if (!CollectionUtils.isEmpty(transshipmentActTypeCriteria)) {
            List<UUID> transshipmentActTypes = transshipmentActTypeCriteria.stream()
                    .map(TransshipmentActTypeDto::getId)
                    .collect(Collectors.toList());

            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.in(transshipmentActTypes));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVehicleNumbers())) {
            condition = condition.and(buildVehicleNumberCondition(searchCriteria.getVehicleNumbers(),
                    TRANSSHIPMENT_ACTS.VEHICLE_NUMBER));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TANKER_ID.in(searchCriteria.getTankerIds()));
        }

        if (searchCriteria.getOperationPointId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID
                    .eq(searchCriteria.getOperationPointId()));
        }

        if (searchCriteria.getDestinationPointId() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID
                    .eq(searchCriteria.getDestinationPointId()));
        }

        if (searchCriteria.getApprovalStatus() != null) {
            condition = condition.and(TRANSSHIPMENT_ACTS.APPROVAL_STATUS
                    .eq(searchCriteria.getApprovalStatus().name()));
        }

        if (searchCriteria.getSalesMarket() != null) {
            condition = condition.and(SHIPMENTS.SALES_MARKET.eq(searchCriteria.getSalesMarket().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getSalesOrderNumbers())) {
            val salesOrderNumberFilter = searchCriteria.getSalesOrderNumbers();

            if (salesOrderNumberFilter.size() == 1) {
                val salesOrderNumberTemplate = QueryUtils
                        .getPatternToLikeCondition(salesOrderNumberFilter.get(0).trim());
                condition = condition.and(SALES_ORDER.FULL_NUMBER.likeIgnoreCase(salesOrderNumberTemplate)
                        .or(SALES_ORDER.ADDITIONAL_AGREEMENT_NUMBER.likeIgnoreCase(salesOrderNumberTemplate)));
            } else {
                val salesOrderNumber = salesOrderNumberFilter.stream()
                        .map(number -> number.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(lower(SALES_ORDER.FULL_NUMBER).in(salesOrderNumber)
                        .or(lower(SALES_ORDER.ADDITIONAL_AGREEMENT_NUMBER).in(salesOrderNumber)));
            }
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTransshipmentStatuses())) {
            condition = condition.and((TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.ne(ActionType.RECEIPT.name())
                    .or(buildTransshipmentStatusesCondition(searchCriteria.getTransshipmentStatuses(),
                            deviationOrRemainder,
                            shipped))));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentStatuses())
                && searchCriteria.getShipmentStatuses().size() == 1) {

            condition = condition.and(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name())
                    .or(buildShipmentStatusesCondition(searchCriteria.getShipmentStatuses(), deviationOrRemainder)));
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

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            val idsFilter = searchCriteria.getIds();
            if (idsFilter.size() == 1) {
                val idTemplate = QueryUtils.getPatternToLikeCondition(idsFilter.get(0).trim());
                condition = condition.and(TRANSSHIPMENT_ACTS.ID.cast(String.class).likeIgnoreCase(idTemplate)
                        .or(TRANSSHIPMENT_ACT_POSITIONS.ID.cast(String.class).likeIgnoreCase(idTemplate)));
            } else {
                val ids = idsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());
                condition = condition.and(TRANSSHIPMENT_ACTS.ID.cast(String.class).in(ids)
                        .or(TRANSSHIPMENT_ACT_POSITIONS.ID.cast(String.class).in(ids)));
            }
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(TRANSSHIPMENT_ACT_POSITIONS.DELETED.isFalse());
        }

        return condition;
    }

    /**
     * CTE, формирующее отфильтрованные списания, которые нужно отобразить в цепочках.
     */
    static CommonTableExpression<? extends Record> buildBaseShortages(
            @NonNull SupplyChainsSearchCriteria searchCriteria) {
        final String baseShortages = "base_shortages";

        return name(baseShortages)
                .as(select(SHORTAGE_ALLOCATIONS.ID.as(SHORTAGE_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.ID.as(POSITION_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.as(ACT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.as(PREV_ACT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.as(INVENTORY_POSITION_ID),
                        INVENTORY_POSITIONS.ID.as(SHORTAGE_INVENTORY_POSITION_ID),
                        INVENTORIES.ID.as(INVENTORY_ID))
                        .from(SHORTAGE_ALLOCATIONS)
                        .join(INVENTORY_POSITIONS)
                            .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                        .join(INVENTORIES)
                            .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                        .join(TRANSSHIPMENT_ACT_POSITIONS)
                            .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID))
                        .join(CONTRACTS)
                            .on(INVENTORY_POSITIONS.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                        .where(buildBaseShortagesCondition(searchCriteria)));
    }

    private static Condition buildBaseShortagesCondition(@NonNull SupplyChainsSearchCriteria searchCriteria) {
        Condition condition = buildChainLinkTypesCondition(searchCriteria.getDocumentTypes(), INVENTORY_ACT);

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())
                || !CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())
                || searchCriteria.getShipmentConditionId() != null
                || !CollectionUtils.isEmpty(searchCriteria.getVehicleNumbers())
                || !CollectionUtils.isEmpty(searchCriteria.getTankerIds())
                || searchCriteria.getDestinationPointId() != null
                || !CollectionUtils.isEmpty(searchCriteria.getTransshipmentStatuses())
                || searchCriteria.getSalesMarket() != null) {

            return falseCondition();
        }

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(INVENTORIES.DATE.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(INVENTORIES.DATE.le(searchCriteria.getTillDate()));
        }

        if (StringUtils.hasText(searchCriteria.getContractNumberTemplate())) {
            val contractNumberTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getContractNumberTemplate());

            condition = condition.and(CONTRACTS.FULL_NUMBER.likeIgnoreCase(contractNumberTemplate));
        }

        if (searchCriteria.getMtrId() != null) {
            condition = condition.and(INVENTORY_POSITIONS.MATERIAL_ID.eq(searchCriteria.getMtrId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getManufacturerIds())) {
            condition = condition.and(INVENTORY_POSITIONS.REFINERY_ID.in(searchCriteria.getManufacturerIds()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDocumentNumbers())) {
            condition = condition.and(buildDocumentNumberCondition(searchCriteria.getDocumentNumbers(),
                    getInventoryNumber()));
        }

        if (searchCriteria.getOperationPointId() != null) {
            condition = condition.and(INVENTORIES.TRANSSHIPMENT_POINT_ID.eq(searchCriteria.getOperationPointId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            val idsFilter = searchCriteria.getIds();
            if (idsFilter.size() == 1) {
                val idTemplate = QueryUtils.getPatternToLikeCondition(idsFilter.get(0).trim());

                condition = condition.and(INVENTORY_POSITIONS.ID.cast(String.class).likeIgnoreCase(idTemplate)
                                .or(INVENTORIES.ID.cast(String.class).likeIgnoreCase(idTemplate)));
            } else {
                val ids = idsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());

                condition = condition.and(INVENTORY_POSITIONS.ID.cast(String.class).in(ids)
                        .or(INVENTORIES.ID.cast(String.class).in(ids)));
            }
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(INVENTORY_POSITIONS.DELETED.isFalse());
        }

        return condition;
    }

    /**
     * CTE, формирующее уникальные сочетания отгрузок и излишков из отфильтрованных позиций.
     */
    static CommonTableExpression<? extends Record> buildBaseShipmentsAndInventories(
            @NonNull CommonTableExpression<? extends Record> basePositions,
            @NonNull CommonTableExpression<? extends Record> baseShortages) {

        final String baseShipmentsAndInventories = "base_shipments_and_inventories";
        return name(baseShipmentsAndInventories)
                .as(selectDistinct(SHIPMENT_ID, INVENTORY_POSITION_ID)
                        .from(basePositions)
                        .union(select(SHIPMENT_ID, INVENTORY_POSITION_ID)
                                .from(baseShortages)));
    }

    /**
     * CTE, формирующее начальные записи в группах с Отгрузкой с НПЗ / Излишком.
     */
    static CommonTableExpression<? extends Record> buildInitialRows(
            @NonNull SupplyChainsSearchCriteria searchCriteria,
            @NonNull CommonTableExpression<? extends Record> baseShipmentsAndInventories) {

        val tankerName = TankerNamesView.getTankerNameByDate(SHIPMENTS.TANKER_ID, SHIPMENTS.SHIPMENT_DATE);

        val receiptInfo = buildReceiptInfo();
        val deviationOrRemainder =
                when(SHIPMENTS.ID.isNotNull().and(receiptInfo.field(VALUE).isNull()), inline((BigDecimal) null))
                .otherwise(coalesce(SHIPMENTS.WEIGHT, INVENTORY_POSITIONS.QUANTITY)
                        .minus(coalesce(receiptInfo.field(VALUE), BigDecimal.ZERO)));

        val query = with(receiptInfo).select(
                baseShipmentsAndInventories.field(SHIPMENT_ID),
                baseShipmentsAndInventories.field(INVENTORY_POSITION_ID),
                getChainGroupNumber().as(CHAIN_GROUP_NUMBER),
                getChainGroupDocNumber().as(CHAIN_GROUP_DOC_NUMBER),
                getChainGroupDocDate().as(CHAIN_GROUP_DOC_DATE),
                getMtrId().as(MTR_ID),
                getMtrName().as(MTR_NAME),
                getContract().as(CONTRACT),
                getRefineryName().as(REFINERY_NAME),
                coalesce(SHIPMENTS.WEIGHT, INVENTORY_POSITIONS.QUANTITY).as(VALUE),
                coalesce(OPERATION_POINT.ID, INV_OPERATION_POINT.ID).as(OPERATION_POINT_ID),
                coalesce(OPERATION_POINT.NAME, INV_OPERATION_POINT.NAME).as(OPERATION_POINT_NAME),
                DESTINATION_POINT.ID.as(DESTINATION_POINT_ID),
                DESTINATION_POINT.NAME.as(DESTINATION_POINT_NAME),
                SHIPMENTS.CCD.as(CUSTOM_CARGO_DECLARATION),
                coalesce(SHIPMENTS.WAYBILL_NUMBER, getInventoryNumber()).as(DOCUMENT_NUMBER),
                getChainGroupDocDate().as(DOCUMENT_DATE),
                coalesce(tankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER).as(DOC_VEHICLE_NUMBER),
                deviationOrRemainder.as(DEVIATION_OR_REMAINDER),
                SHIPMENT_CONDITIONS.ID,
                SHIPMENT_CONDITIONS.NAME,
                SHIPMENT_CONDITIONS.CODE,
                SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                SHIPMENTS.ROUTE_TELEGRAM_NUMBER.as(ROUTE_TELEGRAM_NUMBER),
                SHIPMENTS.TANKER_ID.as(SC_TANKER_ID),
                coalesce(SHIPMENTS.DELETED, INVENTORY_POSITIONS.DELETED).as(DELETED),
                inline(false).as(ADDITIONAL),
                INVENTORIES.ID.as(INVENTORY_ID))
                .from(baseShipmentsAndInventories)
                .leftJoin(SHIPMENTS)
                    .on(baseShipmentsAndInventories.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(baseShipmentsAndInventories.field(INVENTORY_POSITION_ID).eq(INVENTORY_POSITIONS.ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(OPERATION_POINT)
                    .on(SHIPMENTS.DEPARTURE_STATION_ID.eq(OPERATION_POINT.ID))
                .leftJoin(DESTINATION_POINT)
                    .on(SHIPMENTS.DESTINATION_STATION_ID.eq(DESTINATION_POINT.ID))
                .leftJoin(CONTRACTS)
                    .on(INVENTORY_POSITIONS.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .leftJoin(SH_REFINERY)
                    .on(SHIPMENTS.REFINERY_ID.eq(SH_REFINERY.ID))
                .leftJoin(INV_REFINERY)
                    .on(INVENTORY_POSITIONS.REFINERY_ID.eq(INV_REFINERY.ID))
                .leftJoin(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(INV_MTR)
                    .on(INVENTORY_POSITIONS.MATERIAL_ID.eq(INV_MTR.ID))
                .leftJoin(INV_OPERATION_POINT)
                    .on(INV_OPERATION_POINT.ID.eq(INVENTORIES.TRANSSHIPMENT_POINT_ID))
                .leftJoin(receiptInfo)
                    .on(receiptInfo.field(SHIPMENT_ID).isNotDistinctFrom(SHIPMENTS.ID)
                        .and(receiptInfo.field(INVENTORY_POSITION_ID).isNotDistinctFrom(INVENTORY_POSITIONS.ID)))
                .outerApply(tankerName)
                .where(searchCriteria.isShowPrevious()
                        ? trueCondition()
                        : buildShipmentsAndInventoriesCondition(searchCriteria,
                            getChainGroupDocDate(),
                            coalesce(SHIPMENTS.CONTRACT_NUMBER, CONTRACTS.FULL_NUMBER),
                            coalesce(SHIPMENTS.MATERIAL_ID, INVENTORY_POSITIONS.MATERIAL_ID),
                            coalesce(SHIPMENTS.REFINERY_ID, INVENTORY_POSITIONS.REFINERY_ID),
                            SHIPMENTS.CCD,
                            SHIPMENTS.ROUTE_TELEGRAM_NUMBER,
                            coalesce(SHIPMENTS.WAYBILL_NUMBER, getInventoryNumber()),
                            SHIPMENTS.SHIPMENT_CONDITION_ID,
                            SHIPMENTS.VEHICLE_NUMBER,
                            SHIPMENTS.TANKER_ID,
                            coalesce(OPERATION_POINT.ID, INV_OPERATION_POINT.ID),
                            SHIPMENTS.DESTINATION_STATION_ID,
                            SHIPMENTS.SALES_MARKET,
                            deviationOrRemainder,
                            receiptInfo.field(VALUE),
                            SHIPMENTS.ID,
                            INVENTORY_POSITIONS.ID,
                            INVENTORIES.ID,
                            INVENTORY_POSITIONS.SHORTAGE_INDICATOR,
                            coalesce(SHIPMENTS.DELETED, INVENTORY_POSITIONS.DELETED)));

        val deviation = when(receiptInfo.field(VALUE).isNotNull(), SHIPMENTS.WEIGHT.minus(receiptInfo.field(VALUE)))
                .otherwise(inline((BigDecimal) null));
        val additionalShipments = with(receiptInfo).select(
                SHIPMENTS.ID.as(SHIPMENT_ID),
                inline((UUID) null),
                SHIPMENTS.VEHICLE_NUMBER.as(CHAIN_GROUP_NUMBER),
                SHIPMENTS.WAYBILL_NUMBER.as(CHAIN_GROUP_DOC_NUMBER),
                SHIPMENTS.SHIPMENT_DATE.as(CHAIN_GROUP_DOC_DATE),
                MATERIAL_TECHNICAL_RESOURCES.ID.as(MTR_ID),
                MATERIAL_TECHNICAL_RESOURCES.NAME.as(MTR_NAME),
                SHIPMENTS.CONTRACT_NUMBER.as(CONTRACT),
                SH_REFINERY.NAME.as(REFINERY_NAME),
                SHIPMENTS.WEIGHT.as(VALUE),
                OPERATION_POINT.ID.as(OPERATION_POINT_ID),
                OPERATION_POINT.NAME.as(OPERATION_POINT_NAME),
                DESTINATION_POINT.ID.as(DESTINATION_POINT_ID),
                DESTINATION_POINT.NAME.as(DESTINATION_POINT_NAME),
                SHIPMENTS.CCD.as(CUSTOM_CARGO_DECLARATION),
                SHIPMENTS.WAYBILL_NUMBER.as(DOCUMENT_NUMBER),
                SHIPMENTS.SHIPMENT_DATE.as(DOCUMENT_DATE),
                coalesce(tankerName.field(TANKER_NAME_ENGLISH), SHIPMENTS.VEHICLE_NUMBER).as(DOC_VEHICLE_NUMBER),
                deviation.as(DEVIATION_OR_REMAINDER),
                SHIPMENT_CONDITIONS.ID,
                SHIPMENT_CONDITIONS.NAME,
                SHIPMENT_CONDITIONS.CODE,
                SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                SHIPMENTS.ROUTE_TELEGRAM_NUMBER.as(ROUTE_TELEGRAM_NUMBER),
                SHIPMENTS.TANKER_ID.as(SC_TANKER_ID),
                SHIPMENTS.DELETED.as(DELETED),
                inline(true).as(ADDITIONAL),
                inline((UUID) null))
                .from(SHIPMENTS)
                .join(SH_REFINERY)
                    .on(SHIPMENTS.REFINERY_ID.eq(SH_REFINERY.ID))
                .join(SHIPMENT_CONDITIONS)
                    .on(SHIPMENTS.SHIPMENT_CONDITION_ID.eq(SHIPMENT_CONDITIONS.ID))
                .join(OPERATION_POINT)
                    .on(SHIPMENTS.DEPARTURE_STATION_ID.eq(OPERATION_POINT.ID))
                .join(DESTINATION_POINT)
                    .on(SHIPMENTS.DESTINATION_STATION_ID.eq(DESTINATION_POINT.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(SHIPMENTS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .leftJoin(baseShipmentsAndInventories)
                    .on(SHIPMENTS.ID.eq(baseShipmentsAndInventories.field(SHIPMENT_ID)))
                .leftJoin(receiptInfo)
                    .on(receiptInfo.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
                .outerApply(tankerName)
                // Проверка на то что этой отгрузки нет в baseShipmentsAndInventories
                .where(baseShipmentsAndInventories.field(SHIPMENT_ID).isNull()
                        .and(buildShipmentsAndInventoriesCondition(searchCriteria,
                                SHIPMENTS.SHIPMENT_DATE,
                                SHIPMENTS.CONTRACT_NUMBER,
                                SHIPMENTS.MATERIAL_ID,
                                SHIPMENTS.REFINERY_ID,
                                SHIPMENTS.CCD,
                                SHIPMENTS.ROUTE_TELEGRAM_NUMBER,
                                SHIPMENTS.WAYBILL_NUMBER,
                                SHIPMENTS.SHIPMENT_CONDITION_ID,
                                SHIPMENTS.VEHICLE_NUMBER,
                                SHIPMENTS.TANKER_ID,
                                SHIPMENTS.DEPARTURE_STATION_ID,
                                SHIPMENTS.DESTINATION_STATION_ID,
                                SHIPMENTS.SALES_MARKET,
                                deviation,
                                receiptInfo.field(VALUE),
                                SHIPMENTS.ID,
                                inline((UUID) null),
                                inline((UUID) null),
                                inline((Boolean) null),
                                SHIPMENTS.DELETED)));

        val remains = INVENTORY_POSITIONS.QUANTITY.minus(coalesce(receiptInfo.field(VALUE), BigDecimal.ZERO));
        val additionalInventories = with(receiptInfo).select(
                inline((UUID) null),
                INVENTORY_POSITIONS.ID.as(INVENTORY_POSITION_ID),
                INVENTORY_POSITIONS.NUMBER.as(CHAIN_GROUP_NUMBER),
                INVENTORIES.NUMBER.as(CHAIN_GROUP_DOC_NUMBER),
                INVENTORIES.DATE.as(CHAIN_GROUP_DOC_DATE),
                MATERIAL_TECHNICAL_RESOURCES.ID.as(MTR_ID),
                MATERIAL_TECHNICAL_RESOURCES.NAME.as(MTR_NAME),
                CONTRACTS.FULL_NUMBER.as(CONTRACT),
                INV_REFINERY.NAME.as(REFINERY_NAME),
                INVENTORY_POSITIONS.QUANTITY.as(VALUE),
                INV_OPERATION_POINT.ID.as(OPERATION_POINT_ID),
                INV_OPERATION_POINT.NAME.as(OPERATION_POINT_NAME),
                inline((UUID) null),
                inline((String) null),
                inline((String) null),
                getInventoryNumber().as(DOCUMENT_NUMBER),
                INVENTORIES.DATE.as(DOCUMENT_DATE),
                inline((String) null),
                remains.as(DEVIATION_OR_REMAINDER),
                inline((UUID) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((Integer) null),
                INVENTORY_POSITIONS.DELETED.as(DELETED),
                inline(true).as(ADDITIONAL),
                INVENTORIES.ID.as(INVENTORY_ID))
                .from(INVENTORY_POSITIONS)
                .join(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .join(MATERIAL_TECHNICAL_RESOURCES)
                    .on(INVENTORY_POSITIONS.MATERIAL_ID.eq(MATERIAL_TECHNICAL_RESOURCES.ID))
                .join(CONTRACTS)
                    .on(INVENTORY_POSITIONS.SALES_CONTRACT_ID.eq(CONTRACTS.ID))
                .join(INV_REFINERY)
                    .on(INVENTORY_POSITIONS.REFINERY_ID.eq(INV_REFINERY.ID))
                .join(INV_OPERATION_POINT)
                    .on(INV_OPERATION_POINT.ID.eq(INVENTORIES.TRANSSHIPMENT_POINT_ID))
                .leftJoin(baseShipmentsAndInventories)
                    .on(INVENTORY_POSITIONS.ID.eq(baseShipmentsAndInventories.field(INVENTORY_POSITION_ID)))
                .leftJoin(receiptInfo)
                    .on(receiptInfo.field(INVENTORY_POSITION_ID).eq(INVENTORY_POSITIONS.ID))
                // Проверка на то что этого излишка нет в baseShipmentsAndInventories
                .where(baseShipmentsAndInventories.field(INVENTORY_POSITION_ID).isNull()
                        .and(buildShipmentsAndInventoriesCondition(searchCriteria,
                                INVENTORIES.DATE,
                                CONTRACTS.FULL_NUMBER,
                                INVENTORY_POSITIONS.MATERIAL_ID,
                                INVENTORY_POSITIONS.REFINERY_ID,
                                inline((String) null),
                                inline((String) null),
                                getInventoryNumber(),
                                inline((UUID) null),
                                inline((String) null),
                                inline((Integer) null),
                                INV_OPERATION_POINT.ID,
                                inline((UUID) null),
                                inline((String) null),
                                remains,
                                receiptInfo.field(VALUE),
                                inline((UUID) null),
                                INVENTORY_POSITIONS.ID,
                                INVENTORIES.ID,
                                INVENTORY_POSITIONS.SHORTAGE_INDICATOR,
                                INVENTORY_POSITIONS.DELETED)));

        // Объединяем Отгрузки / Излишки из отфильтрованных позиций, с теми, которые попали
        // под общие условия фильтрации, и не присутствуют в отфильтрованных позициях.
        final String shipmentsAndInventoriesInfo = "initial_rows";
        return name(shipmentsAndInventoriesInfo)
                .as(query
                        .unionAll(additionalShipments)
                        .unionAll(additionalInventories));
    }

    /**
     * Cte для получения суммарного объема первичных позиций сгруппированных по отгрузке и излишку.
     */
    private static CommonTableExpression<? extends Record> buildReceiptInfo() {
        val firstShoulderPositions = TRANSSHIPMENT_ACT_POSITIONS.as("first_shoulder_positions");

        final String receiptInfo = "receipt_info";
        return name(receiptInfo).as(
                select(sum(firstShoulderPositions.VALUE).as(VALUE),
                        firstShoulderPositions.SHIPMENT_ID.as(SHIPMENT_ID),
                        firstShoulderPositions.INVENTORY_POSITION_ID.as(INVENTORY_POSITION_ID))
                        .from(firstShoulderPositions)
                        .where(firstShoulderPositions.PREVIOUS_ACT_ID.isNull())
                                .and(firstShoulderPositions.DELETED.isFalse())
                        .groupBy(firstShoulderPositions.SHIPMENT_ID.as(SHIPMENT_ID),
                                firstShoulderPositions.INVENTORY_POSITION_ID.as(INVENTORY_POSITION_ID)));
    }

    private static Condition buildShipmentsAndInventoriesCondition(@NonNull SupplyChainsSearchCriteria searchCriteria,
                                                                   Field<LocalDate> date,
                                                                   Field<String> contractNumber,
                                                                   Field<UUID> mtrId,
                                                                   Field<UUID> refineryId,
                                                                   Field<String> ccd,
                                                                   Field<String> routeTelegramNumber,
                                                                   Field<String> documentNumber,
                                                                   Field<UUID> shipmentConditionId,
                                                                   Field<String> vehicleNumber,
                                                                   Field<Integer> tankerId,
                                                                   Field<UUID> operationPoint,
                                                                   Field<UUID> destinationPoint,
                                                                   Field<String> salesMarket,
                                                                   Field<BigDecimal> deviationOrRemainder,
                                                                   Field<BigDecimal> shipped,
                                                                   Field<UUID> shipmentId,
                                                                   Field<UUID> invPositionId,
                                                                   Field<UUID> invId,
                                                                   Field<Boolean> shortage,
                                                                   Field<Boolean> deleted) {

        // В случае, если строка инвентаризации - проверяем, что это именно излишек, а не списание
        Condition condition = (shipmentId.isNotNull().or(shortage.isFalse()))
                .and(buildChainLinkTypesCondition(searchCriteria.getDocumentTypes(), shipmentId, invPositionId));

        if (searchCriteria.getSinceDate() != null) {
            condition = condition.and(date.ge(searchCriteria.getSinceDate()));
        }

        if (searchCriteria.getTillDate() != null) {
            condition = condition.and(date.le(searchCriteria.getTillDate()));
        }

        if (StringUtils.hasText(searchCriteria.getContractNumberTemplate())) {
            val contractNumberTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getContractNumberTemplate());

            condition = condition.and(contractNumber.likeIgnoreCase(contractNumberTemplate));
        }

        if (searchCriteria.getMtrId() != null) {
            condition = condition.and(mtrId.eq(searchCriteria.getMtrId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getManufacturerIds())) {
            condition = condition.and(refineryId.in(searchCriteria.getManufacturerIds()));
        }

        if (StringUtils.hasText(searchCriteria.getCustomsCargoDeclaration())) {
            val customsCargoDeclarationTemplate =
                    QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomsCargoDeclaration().trim());

            condition = condition.and(ccd.likeIgnoreCase(customsCargoDeclarationTemplate));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getRouteTelegrams())) {
            condition = condition.and(buildRouteTelegramsCondition(searchCriteria.getRouteTelegrams(),
                    routeTelegramNumber));
        }

        if (searchCriteria.getWithDeviations() != null) {
            condition = condition.and(shipmentId.isNull()
                    .or(buildDeviationsCondition(searchCriteria.getWithDeviations(), deviationOrRemainder)));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getDocumentNumbers())) {
            condition = condition.and(buildDocumentNumberCondition(searchCriteria.getDocumentNumbers(),
                    documentNumber));
        }

        if (searchCriteria.getShipmentConditionId() != null) {
            condition = condition.and(shipmentConditionId.eq(searchCriteria.getShipmentConditionId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getVehicleNumbers())) {
            condition = condition.and(buildVehicleNumberCondition(searchCriteria.getVehicleNumbers(), vehicleNumber));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTankerIds())) {
            condition = condition.and(tankerId.in(searchCriteria.getTankerIds()));
        }

        if (searchCriteria.getOperationPointId() != null) {
            condition = condition.and(operationPoint.eq(searchCriteria.getOperationPointId()));
        }

        if (searchCriteria.getDestinationPointId() != null) {
            condition = condition.and(destinationPoint.eq(searchCriteria.getDestinationPointId()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTransshipmentStatuses())) {
            condition = condition.and(shipmentId.isNotNull()
                    .or(buildTransshipmentStatusesCondition(searchCriteria.getTransshipmentStatuses(),
                            deviationOrRemainder,
                            shipped)));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getShipmentStatuses())
                && searchCriteria.getShipmentStatuses().size() == 1) {

            condition = condition.and(shipmentId.isNull()
                    .or(buildShipmentStatusesCondition(searchCriteria.getShipmentStatuses(), deviationOrRemainder)));
        }

        if (searchCriteria.getSalesMarket() != null) {
            condition = condition.and(salesMarket.eq(searchCriteria.getSalesMarket().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            val idsFilter = searchCriteria.getIds();
            if (idsFilter.size() == 1) {
                val idTemplate = QueryUtils.getPatternToLikeCondition(idsFilter.get(0).trim());
                Condition shipmentIdCondition = shipmentId.isNotNull()
                        .and(shipmentId.cast(String.class).likeIgnoreCase(idTemplate));

                Condition inventoryIdCondition = invPositionId.isNotNull()
                        .and(invPositionId.cast(String.class).likeIgnoreCase(idTemplate)
                                .or(invId.cast(String.class).likeIgnoreCase(idTemplate)));

                condition = condition.and(shipmentIdCondition.or(inventoryIdCondition));
            } else {
                val ids = idsFilter.stream()
                        .map(s -> s.trim().toLowerCase())
                        .distinct()
                        .collect(Collectors.toList());

                Condition shipmentIdCondition = shipmentId.isNotNull()
                        .and(shipmentId.cast(String.class).in(ids));

                Condition inventoryIdCondition = invPositionId.isNotNull()
                        .and(invPositionId.cast(String.class).in(ids)
                                .or(invId.cast(String.class).in(ids)));

                condition = condition.and(shipmentIdCondition.or(inventoryIdCondition));
            }
        }

        if (!searchCriteria.isShowDeleted()) {
            condition = condition.and(deleted.isFalse());
        }

        return condition;
    }

    static Condition buildChainLinkTypesCondition(List<ChainLinkType> chainLinkTypes,
                                                  Field<UUID> shipmentId,
                                                  Field<UUID> inventoryPositionId) {

        return shipmentId.isNotNull().and(buildChainLinkTypesCondition(chainLinkTypes, SHIPMENT))
                .or(inventoryPositionId.isNotNull().and(buildChainLinkTypesCondition(chainLinkTypes, INVENTORY_ACT)));
    }

    static Condition buildChainLinkTypesCondition(List<ChainLinkType> chainLinkTypes,
                                                  ChainLinkType requiredType) {

        return CollectionUtils.isEmpty(chainLinkTypes) || chainLinkTypes.contains(requiredType)
                ? noCondition()
                : falseCondition();
    }

    private static Condition buildRouteTelegramsCondition(List<String> routeTelegramsFilter,
                                                          Field<String> routeTelegramNumber) {
        if (routeTelegramsFilter.size() == 1) {
            val routeTelegramTemplate = QueryUtils.getPatternToLikeCondition(routeTelegramsFilter.get(0).trim());

            return routeTelegramNumber.likeIgnoreCase(routeTelegramTemplate);
        } else {
            val routeTelegrams = routeTelegramsFilter.stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());
            return lower(routeTelegramNumber).in(routeTelegrams);
        }
    }

    private static Condition buildDocumentNumberCondition(List<String> documentNumbersFilter,
                                                          Field<String> documentNumber) {
        if (documentNumbersFilter.size() == 1) {
            val documentNumberTemplate = QueryUtils.getPatternToLikeCondition(documentNumbersFilter.get(0).trim());
            return documentNumber.likeIgnoreCase(documentNumberTemplate);
        } else {
            val documentNumbers = documentNumbersFilter.stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());
            return lower(documentNumber).in(documentNumbers);
        }
    }

    private static Condition buildVehicleNumberCondition(List<String> vehicleNumberFilter,
                                                         Field<String> vehicleNumber) {
        if (vehicleNumberFilter.size() == 1) {
            val vehicleNumberTemplate = QueryUtils.getPatternToLikeCondition(vehicleNumberFilter.get(0).trim());
            return vehicleNumber.likeIgnoreCase(vehicleNumberTemplate);
        } else {
            val vehicleNumbers = vehicleNumberFilter.stream()
                    .map(s -> s.trim().toLowerCase())
                    .distinct()
                    .collect(Collectors.toList());

            return lower(vehicleNumber).in(vehicleNumbers);
        }
    }

    /**
     * Построение условия для фильтра отклонения при приеме.
     * Используется только для актов отгрузки и отгрузок с НПЗ.
     */
    private static Condition buildDeviationsCondition(@NonNull Boolean withDeviations,
                                                      Field<BigDecimal> deviation) {
        return withDeviations
                ? deviation.ne(BigDecimal.ZERO)
                : deviation.eq(BigDecimal.ZERO);
    }

    /**
     * Построение условия для фильтра статус поставки.
     * Используется только для излишков и актов приема.
     */
    private static Condition buildTransshipmentStatusesCondition(List<TransshipmentStatus> transshipmentStatuses,
                                                                 Field<BigDecimal> remains,
                                                                 Field<BigDecimal> shipped) {
        Condition condition = noCondition();

        if (transshipmentStatuses.contains(TransshipmentStatus.COMPLETELY)) {
            condition = condition.or(shipped.isNotNull().and(remains.le(BigDecimal.ZERO)));
        }

        if (transshipmentStatuses.contains(TransshipmentStatus.PARTLY)) {
            condition = condition.or(shipped.isNotNull().and(remains.gt(BigDecimal.ZERO)));
        }

        if (transshipmentStatuses.contains(TransshipmentStatus.NOT_TRANSSHIPPED)) {
            condition = condition.or(shipped.isNull());
        }

        return condition;
    }

    /**
     * Построение условия для фильтра статус отгрузки.
     * Используется только для актов отгрузки и отгрузок с НПЗ.
     */
    private static Condition buildShipmentStatusesCondition(List<ShipmentStatus> shipmentStatuses,
                                                            Field<BigDecimal> deviation) {
        if (shipmentStatuses.contains(ShipmentStatus.ACCEPTED)) {
            return deviation.isNotNull();
        } else if (shipmentStatuses.contains(ShipmentStatus.ON_THE_WAY)) {
            return deviation.isNull();
        }

        return noCondition();
    }

    /**
     * CTE, формирующее сочетания дополнительных отгрузок и излишков,
     * не присутствующих в отфильтрованных позициях.
     */
    static CommonTableExpression<? extends Record> buildAdditionalShipmentsAndInventories(
            @NonNull CommonTableExpression<? extends Record> initialRows) {

        final String additionalShipmentsAndInventories = "additional_shipments_and_inventories";
        return name(additionalShipmentsAndInventories)
                .as(select(SHIPMENT_ID, INVENTORY_POSITION_ID)
                        .from(initialRows)
                        .where(ADDITIONAL.isTrue()));
    }

    /**
     * CTE, формирующее все сочетания отгрузок и излишков для, которых нужно построить цепочку.
     * В рамках данного CTE объединяются Отгрузки / Излишки из первоначально отфильтрованных актов,
     * а также дополнительные Отгрузки / Излишки, которые попали под условия фильтрации.
     */
    static CommonTableExpression<? extends Record> buildAllShipmentsAndInventories(
            @NonNull CommonTableExpression<? extends Record> baseShipmentsAndInventories,
            @NonNull CommonTableExpression<? extends Record> additionalShipmentsAndInventories) {

        final String allShipmentsAndInventories = "all_shipments_and_inventories";
        return name(allShipmentsAndInventories)
                .as(select(SHIPMENT_ID, INVENTORY_POSITION_ID)
                        .from(baseShipmentsAndInventories)
                        .unionAll(select(SHIPMENT_ID, INVENTORY_POSITION_ID)
                                .from(additionalShipmentsAndInventories)));
    }

    /**
     * CTE, формирующее цепочку актов, начиная от самого первого плеча.
     */
    static CommonTableExpression<? extends Record> buildActsChain(
            @NonNull CommonTableExpression<? extends Record> shipmentsAndInventories) {

        final String actsChain = "acts_chain";
        CommonTableExpression<? extends Record> actsChainCte = name(actsChain)
                .as(select(TRANSSHIPMENT_ACT_POSITIONS.ID.as(POSITION_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.as(INVENTORY_POSITION_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.VALUE.as(VALUE),
                        TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION.as(CUSTOM_CARGO_DECLARATION),
                        TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID.as(PLAN_BATCH_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.DELETED.as(DELETED),
                        TRANSSHIPMENT_ACTS.ID.as(ACT_ID),
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS.as(APPROVAL_STATUS),
                        TRANSSHIPMENT_ACTS.NUMBER.as(DOCUMENT_NUMBER),
                        TRANSSHIPMENT_ACTS.DATE.as(DOCUMENT_DATE),
                        TRANSSHIPMENT_ACTS.TANKER_ID,
                        TRANSSHIPMENT_ACTS.VEHICLE_NUMBER,
                        TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID,
                        TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                        TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION,
                        TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID,
                        TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID,
                        TRANSSHIPMENT_ACTS.SALES_ORDER_ID.as(ACT_SALES_ORDER_ID),
                        TRANSSHIPMENT_ACTS.SALES_ORDER_POSITION_ID.as(ACT_SALES_ORDER_POSITION_ID),
                        TRANSSHIPMENT_ACT_TYPES.NAME.as(TYPE_NAME),
                        TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.as(ACTION_TYPE),
                        // Номер группы: считается в пределах одной отгрузки как порядок сортировки по дате и номеру.
                        rowNumber().over().partitionBy(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID)
                                .orderBy(TRANSSHIPMENT_ACTS.DATE, TRANSSHIPMENT_ACTS.NUMBER)
                                .as(GROUP_NUMBER),
                        // Номер плеча (для приема по умолчанию 1, для отгрузки по умолчанию 2)
                        when(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()),
                                inline(DEFAULT_SHOULDER_NUMBER))
                                .otherwise(inline(DEFAULT_SHOULDER_NUMBER).plus(1)).as(SHOULDER_NUMBER),
                        // Шаг - глубина рекурсии (по умолчанию 0)
                        inline(DEFAULT_STEP).as(STEP),
                        castNull(String.class).as(PREVIOUS_DOCUMENT_NUMBER),
                        castNull(LocalDate.class).as(PREVIOUS_DOCUMENT_DATE))
                        .from(TRANSSHIPMENT_ACT_POSITIONS)
                        .join(TRANSSHIPMENT_ACTS)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                        .join(TRANSSHIPMENT_ACT_TYPES)
                            .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                        .join(shipmentsAndInventories)
                            .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                    .isNotDistinctFrom(shipmentsAndInventories.field(SHIPMENT_ID))
                                    .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID
                                            .isNotDistinctFrom(shipmentsAndInventories
                                                    .field(INVENTORY_POSITION_ID))))
                        .where(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.isNull())
                        .unionAll(select(TRANSSHIPMENT_ACT_POSITIONS.ID,
                                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID,
                                TRANSSHIPMENT_ACT_POSITIONS.VALUE,
                                TRANSSHIPMENT_ACT_POSITIONS.CUSTOMS_CARGO_DECLARATION,
                                TRANSSHIPMENT_ACT_POSITIONS.PLAN_BATCH_ID,
                                TRANSSHIPMENT_ACT_POSITIONS.DELETED,
                                TRANSSHIPMENT_ACTS.ID,
                                TRANSSHIPMENT_ACTS.APPROVAL_STATUS,
                                TRANSSHIPMENT_ACTS.NUMBER,
                                TRANSSHIPMENT_ACTS.DATE,
                                TRANSSHIPMENT_ACTS.TANKER_ID,
                                TRANSSHIPMENT_ACTS.VEHICLE_NUMBER,
                                TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID,
                                TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP,
                                TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION,
                                TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID,
                                TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID,
                                TRANSSHIPMENT_ACTS.SALES_ORDER_ID,
                                TRANSSHIPMENT_ACTS.SALES_ORDER_POSITION_ID,
                                TRANSSHIPMENT_ACT_TYPES.NAME,
                                TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE,
                                // В случае перехода на новое плечо, заново рассчитываем номер группы в его пределах,
                                // иначе проставляем номер группы из дочернего документа.
                                when(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()),
                                        getField(actsChain, GROUP_NUMBER))
                                        .otherwise(rowNumber().over()
                                                .partitionBy(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID)
                                                .orderBy(TRANSSHIPMENT_ACTS.DATE, TRANSSHIPMENT_ACTS.NUMBER))
                                        .as(GROUP_NUMBER),
                                // Если текущий акт - акт приема, номер плеча остается тем же,
                                // иначе добавляем 1 к номеру плеча.
                                when(TRANSSHIPMENT_ACT_TYPES.ACTION_TYPE.eq(ActionType.RECEIPT.name()),
                                        getField(actsChain, SHOULDER_NUMBER))
                                        .otherwise(getField(actsChain, SHOULDER_NUMBER).plus(1)),
                                // На каждом следующем шаге рекурсии, добавляем 1 к шагу.
                                getField(actsChain, STEP).plus(1),
                                getField(actsChain, DOCUMENT_NUMBER),
                                getField(actsChain, DOCUMENT_DATE))
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .join(getTable(actsChain))
                                    .on(TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(getField(actsChain, ACT_ID)))
                                .join(TRANSSHIPMENT_ACTS)
                                    .on(TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(TRANSSHIPMENT_ACTS.ID))
                                .join(TRANSSHIPMENT_ACT_TYPES)
                                    .on(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_ACT_TYPE_ID.eq(TRANSSHIPMENT_ACT_TYPES.ID))
                                .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                        .isNotDistinctFrom(getField(actsChain, SHIPMENT_ID))
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID
                                                .isNotDistinctFrom(getField(actsChain, INVENTORY_POSITION_ID))))));

        // Добавляем к выборке столбец с расчетом максимального номера плеча для каждой позиции.
        // Он необходим для корректного расчета номера группы в случае последующего схлопывания этой позиции.
        return name(actsChain)
                .as(withRecursive(actsChainCte)
                        .select(actsChainCte.asterisk(),
                                max(actsChainCte.field(SHOULDER_NUMBER)).over().partitionBy(POSITION_ID)
                                        .as(MAX_SHOULDER_NUMBER))
                        .from(actsChainCte));
    }

    /**
     * CTE, получающее списания для каждой цепочки.
     */
    static CommonTableExpression<? extends Record> buildShortagesChain(
            @NonNull CommonTableExpression<? extends Record> actsChain) {

        final String shortagesChain = "shortages_chain";
        CommonTableExpression<? extends Record> shortagesChainCte =  name(shortagesChain)
                .as(select(SHORTAGE_ALLOCATIONS.ID.as(SHORTAGE_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID.as(SHIPMENT_ID),
                        TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID.as(INVENTORY_POSITION_ID),
                        SHORTAGE_ALLOCATIONS.VALUE.as(VALUE),
                        // Номер группы и плечо оставляем такой же, как и у предыдущего плеча
                        actsChain.field(GROUP_NUMBER).as(GROUP_NUMBER),
                        actsChain.field(SHOULDER_NUMBER).as(SHOULDER_NUMBER),
                        // Глубину рекурсии увеличиваем на 1, чтобы отобразить списание ниже акта приема
                        actsChain.field(STEP).plus(1).as(STEP),
                        actsChain.field(DOCUMENT_NUMBER).as(PREV_NUMBER),
                        actsChain.field(DOCUMENT_DATE).as(PREV_DATE),
                        INVENTORY_POSITIONS.DELETED.as(DELETED),
                        INVENTORY_POSITIONS.ID.as(SHORTAGE_INVENTORY_POSITION_ID),
                        INVENTORY_POSITIONS.INVENTORY_ID.as(INVENTORY_ID))
                        .from(actsChain)
                        .join(SHORTAGE_ALLOCATIONS)
                            .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.eq(actsChain.field(POSITION_ID)))
                        .join(INVENTORY_POSITIONS)
                            .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                        .join(TRANSSHIPMENT_ACT_POSITIONS)
                            .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID.eq(TRANSSHIPMENT_ACT_POSITIONS.ID)));

        return name(shortagesChain)
                .as(withRecursive(shortagesChainCte)
                        .select(shortagesChainCte.asterisk(),
                                max(shortagesChainCte.field(SHOULDER_NUMBER)).over().partitionBy(SHORTAGE_ID)
                                        .as(MAX_SHOULDER_NUMBER))
                        .from(shortagesChainCte));
    }

    /**
     * CTE, формирующее список id позиций, которые необходимо отобразить в цепочке.
     * Используется для показа предыдущих и дочерних позиций, не подошедших по фильтру,
     * а также позиций, которые связаны с дополнительными Отгрузками / Излишками.
     */
    static CommonTableExpression<? extends Record> buildPositions(
            @NonNull CommonTableExpression<? extends Record> basePositions,
            @NonNull CommonTableExpression<? extends Record> baseShortages,
            @NonNull CommonTableExpression<? extends Record> additionalShipmentsAndInventories,
            CommonTableExpression<? extends Record> childRecordsCte,
            CommonTableExpression<? extends Record> previousRecordsCte) {

        Select<Record1<UUID>> selectQuery = selectDistinct(POSITION_ID)
                .from(select(basePositions.field(POSITION_ID).as(POSITION_ID))
                        .from(basePositions));

        // В случае показа предыдущих позиций, добавляем к отфильтрованным позициям их родительские записи,
        // а также предыдущие записи для отфильтрованных списаний
        if (previousRecordsCte != null) {
            final String previousRecordsForShortages = "previous_records_for_shortages";
            CommonTableExpression<? extends Record> previousRecordsForShortagesCte = buildRelatedCte(baseShortages,
                    TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(getField(previousRecordsForShortages, PREV_ACT_ID)),
                    previousRecordsForShortages);

            selectQuery = selectQuery
                    .unionAll(withRecursive(previousRecordsCte)
                            .select(previousRecordsCte.field(POSITION_ID))
                            .from(previousRecordsCte))
                    .unionAll(withRecursive(previousRecordsForShortagesCte)
                            .select(previousRecordsForShortagesCte.field(POSITION_ID))
                            .from(previousRecordsForShortagesCte));
        }

        // В случае показа дочерних позиций, добавляем к отфильтрованным позициям их дочерние записи,
        // а также дочерние записи для дополнительных Отгрузок / Излишков.
        if (childRecordsCte != null) {
            selectQuery = selectQuery
                    .unionAll(withRecursive(childRecordsCte)
                            .select(childRecordsCte.field(POSITION_ID))
                            .from(childRecordsCte))
                    .unionAll(with(additionalShipmentsAndInventories)
                            .select(TRANSSHIPMENT_ACT_POSITIONS.ID.as(POSITION_ID))
                            .from(TRANSSHIPMENT_ACT_POSITIONS)
                            .join(additionalShipmentsAndInventories)
                                .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                        .isNotDistinctFrom(additionalShipmentsAndInventories.field(SHIPMENT_ID))
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID
                                                .isNotDistinctFrom(additionalShipmentsAndInventories
                                                        .field(INVENTORY_POSITION_ID)))));
        }

        final String positions = "positions";
        return name(positions)
                .as(selectQuery);
    }

    /**
     * CTE, формирующее список id списаний, которые необходимо отобразить в цепочке.
     * Используется для показа базовых, а также дочерних к базовым актам списаний, не подошедших по фильтру,
     * и списаний, которые связаны с дополнительными Отгрузками / Излишками.
     */
    static CommonTableExpression<? extends Record> buildShortages(
            @NonNull CommonTableExpression<? extends Record> baseShortages,
            @NonNull CommonTableExpression<? extends Record> additionalShipmentsAndInventories,
            CommonTableExpression<? extends Record> childActPositions) {

        Select<Record1<UUID>> selectQuery = selectDistinct(SHORTAGE_ID)
                .from(select(baseShortages.field(SHORTAGE_ID).as(SHORTAGE_ID))
                        .from(baseShortages));

        if (childActPositions != null) {
            selectQuery = selectQuery
                    // В случае показа дочерних списаний, добавляем к отфильтрованным позициям их дочерние списания
                    .unionAll(withRecursive(childActPositions)
                            .select(SHORTAGE_ALLOCATIONS.ID.as(SHORTAGE_ID))
                            .from(SHORTAGE_ALLOCATIONS)
                            .join(TRANSSHIPMENT_ACT_POSITIONS)
                                .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID
                                        .eq(TRANSSHIPMENT_ACT_POSITIONS.ID))
                            .join(INVENTORY_POSITIONS)
                                .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID)))
                    // а также дочерние списания для дополнительных Отгрузок / Излишков.
                    .unionAll(with(additionalShipmentsAndInventories)
                            .select(SHORTAGE_ALLOCATIONS.ID.as(SHORTAGE_ID))
                            .from(SHORTAGE_ALLOCATIONS)
                            .join(INVENTORY_POSITIONS)
                                .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(INVENTORY_POSITIONS.ID))
                            .join(TRANSSHIPMENT_ACT_POSITIONS)
                                .on(SHORTAGE_ALLOCATIONS.TRANSSHIPMENT_ACT_POSITION_ID
                                        .eq(TRANSSHIPMENT_ACT_POSITIONS.ID))
                            .join(additionalShipmentsAndInventories)
                                .on(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                        .isNotDistinctFrom(additionalShipmentsAndInventories.field(SHIPMENT_ID))
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID
                                                .isNotDistinctFrom(additionalShipmentsAndInventories
                                                        .field(INVENTORY_POSITION_ID)))));
        }

        final String shortages = "shortages";
        return name(shortages)
                .as(selectQuery);
    }

    /**
     * Формируем родительские позиции для подошедших по фильтру позиций актов.
     */
    static CommonTableExpression<? extends Record> buildPreviousRecords(
            @NonNull CommonTableExpression<? extends Record> basePositions) {

        final String previousRecords = "previous_records";
        return buildRelatedCte(basePositions,
                TRANSSHIPMENT_ACT_POSITIONS.ACT_ID.eq(getField(previousRecords, PREV_ACT_ID)),
                previousRecords);
    }

    /**
     * Формируем дочерние позиции для подошедших по фильтру позиций актов.
     */
    static CommonTableExpression<? extends Record> buildChildRecords(
            @NonNull CommonTableExpression<? extends Record> basePositions) {

        final String childRecords = "child_records";
        return buildRelatedCte(basePositions,
                TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID.eq(getField(childRecords, ACT_ID)),
                childRecords);
    }

    /**
     * CTE для получения родительских/дочерних позиций для отфильтрованных позиций актов и списаний.
     */
    private static CommonTableExpression<? extends Record> buildRelatedCte(
            @NonNull CommonTableExpression<? extends Record> basePositions,
            @NonNull Condition joinCondition,
            @NotBlank String cteName) {

        return name(cteName)
                .as(select(basePositions.field(POSITION_ID).as(POSITION_ID),
                        basePositions.field(ACT_ID).as(ACT_ID),
                        basePositions.field(SHIPMENT_ID).as(SHIPMENT_ID),
                        basePositions.field(INVENTORY_POSITION_ID).as(INVENTORY_POSITION_ID),
                        basePositions.field(PREV_ACT_ID).as(PREV_ACT_ID))
                        .from(basePositions)
                        .unionAll(select(TRANSSHIPMENT_ACT_POSITIONS.ID,
                                TRANSSHIPMENT_ACT_POSITIONS.ACT_ID,
                                TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID,
                                TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID,
                                TRANSSHIPMENT_ACT_POSITIONS.PREVIOUS_ACT_ID)
                                .from(TRANSSHIPMENT_ACT_POSITIONS)
                                .join(getTable(cteName))
                                    .on(joinCondition)
                                .where(TRANSSHIPMENT_ACT_POSITIONS.SHIPMENT_ID
                                                .isNotDistinctFrom(getField(cteName, SHIPMENT_ID))
                                        .and(TRANSSHIPMENT_ACT_POSITIONS.INVENTORY_POSITION_ID
                                                .isNotDistinctFrom(getField(cteName, INVENTORY_POSITION_ID))))));
    }

    static Field<String> getShoulderNumberField(CommonTableExpression<? extends Record> chain) {
        Field<String> shoulderNumberField = cast(chain.field(SHOULDER_NUMBER), String.class);
        return groupConcatDistinct(shoulderNumberField)
                .orderBy(shoulderNumberField.desc())
                .separator("/");
    }

    static Field<String> getInventoryNumber() {
        return getInventoryNumber(INVENTORIES, INVENTORY_POSITIONS);
    }

    static Field<String> getInventoryNumber(Inventories inventories,
                                            InventoryPositions inventoryPositions) {

        return concat(inventories.NUMBER, inline(" ("), inventoryPositions.NUMBER, inline(")"));
    }

    static Field<String> getChainGroupNumber() {
        return coalesce(SHIPMENTS.VEHICLE_NUMBER, INVENTORY_POSITIONS.NUMBER);
    }

    static Field<String> getChainGroupDocNumber() {
        return coalesce(SHIPMENTS.WAYBILL_NUMBER, INVENTORIES.NUMBER);
    }

    static Field<LocalDate> getChainGroupDocDate() {
        return coalesce(SHIPMENTS.SHIPMENT_DATE, INVENTORIES.DATE);
    }

    static Field<UUID> getMtrId() {
        return coalesce(MATERIAL_TECHNICAL_RESOURCES.ID, INV_MTR.ID);
    }

    static Field<String> getMtrName() {
        return coalesce(MATERIAL_TECHNICAL_RESOURCES.NAME, INV_MTR.NAME);
    }

    static Field<String> getContract() {
        return coalesce(SHIPMENTS.CONTRACT_NUMBER, CONTRACTS.FULL_NUMBER);
    }

    static Field<String> getRefineryName() {
        return coalesce(SH_REFINERY.NAME, INV_REFINERY.NAME);
    }
}
