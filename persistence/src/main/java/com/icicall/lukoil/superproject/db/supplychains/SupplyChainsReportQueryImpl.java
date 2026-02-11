package com.icicall.lukoil.superproject.db.supplychains;

import com.icicall.lukoil.superproject.application.supplychains.SupplyChainsReportQuery;
import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActTypeDto;
import com.icicall.lukoil.superproject.common.web.enums.ApprovalStatus;
import com.icicall.lukoil.superproject.common.web.enums.TransferStatus;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.shipmentconditions.ShipmentConditionDto;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainGroupDto;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainGroupOperation;
import com.icicall.lukoil.superproject.common.web.supplychains.ChainOperation;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainReportDto;
import com.icicall.lukoil.superproject.common.web.supplychains.SupplyChainsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.ActionTypeConverter;
import com.icicall.lukoil.superproject.db.converters.ApprovalStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransferStatusConverter;
import com.icicall.lukoil.superproject.db.converters.TransportationTypeConverter;
import com.icicall.lukoil.superproject.db.tankers.TankerNamesView;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType.INVENTORY_ACT;
import static com.icicall.lukoil.superproject.common.web.supplychains.ChainLinkType.TRANSSHIPMENT_ACT;
import static com.icicall.lukoil.superproject.db.Constants.DEFAULT_GROUP_NUMBER;
import static com.icicall.lukoil.superproject.db.Constants.DEFAULT_SHOULDER_NUMBER;
import static com.icicall.lukoil.superproject.db.Constants.DEFAULT_STEP;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORIES;
import static com.icicall.lukoil.superproject.db.Tables.INVENTORY_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.PLAN_BATCHES;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SHIPPING_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.Tables.SHORTAGE_ALLOCATIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.LOADING_ORDERS;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.buildLoadingOrdersInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.LoadingOrdersInfoView.collectLoadingOrdersInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.STAMP_DATES;
import static com.icicall.lukoil.superproject.db.cargomovement.StampDatesInfoView.buildStampDatesInfo;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActQueriesUtils.calculateDrainDeviationPercent;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.ADDITIONAL_DOCUMENTS_TRANSFER_STATUS;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildAdditionalDocumentsRequestStatus;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.buildDefaultTransferStatusValues;
import static com.icicall.lukoil.superproject.db.cargomovement.TransshipmentActsTransferStatusesView.getAdditionalDocumentsTransferStatusField;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.ACTION_TYPE;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.ACT_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.ACT_SALES_ORDER_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.ACT_SALES_ORDER_POSITION_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.APPROVAL_STATUS;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.CHAIN_GROUP_DOC_DATE;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.CHAIN_GROUP_DOC_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.CHAIN_GROUP_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.CONTRACT;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.CUSTOM_CARGO_DECLARATION;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.DESTINATION_POINT;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.DESTINATION_POINT_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.DESTINATION_POINT_NAME;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.DOC_VEHICLE_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.GROUP_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.INVENTORY_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.INVENTORY_POSITION_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.INV_MTR;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.INV_REFINERY;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.MAX_SHOULDER_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.MTR_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.MTR_NAME;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.OPERATION_POINT;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.OPERATION_POINT_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.OPERATION_POINT_NAME;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.PLAN_BATCH_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.PREVIOUS_DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.PREVIOUS_DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.PREV_DATE;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.PREV_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.REFINERY_NAME;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SC_TANKER_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHIPMENT_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHORTAGE_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHORTAGE_INV;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHORTAGE_INVENTORY_POSITION_ID;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHORTAGE_INV_POS;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHOULDER_NUMBER;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SHOULDER_NUMBER_STRING;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.SH_REFINERY;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.STEP;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.TRANSFER_STATUS;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.TYPE_NAME;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildActsChain;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildAdditionalShipmentsAndInventories;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildAllShipmentsAndInventories;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildBasePositions;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildBaseShipmentsAndInventories;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildBaseShortages;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildChainLinkTypesCondition;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildChildRecords;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildInitialRows;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildPositions;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildPreviousRecords;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildShortages;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.buildShortagesChain;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getChainGroupDocDate;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getChainGroupDocNumber;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getChainGroupNumber;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getContract;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getInventoryNumber;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getMtrId;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getMtrName;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getRefineryName;
import static com.icicall.lukoil.superproject.db.supplychains.SupplyChainsInfoView.getShoulderNumberField;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.POSITION_REMAINS;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildDeviationOrRemainderField;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildRemainsInfo;
import static com.icicall.lukoil.superproject.db.transshipmentacts.deviations.TransshipmentActDeviationUtils.buildShippedVolume;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.STATUS;
import static com.icicall.lukoil.superproject.db.views.IntegrationRequestStatusViews.buildCurrentRequestStatus;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DELETED;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DEVIATION_OR_REMAINDER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_DATE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.DOCUMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.POSITION_ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ROUTE_TELEGRAM_NUMBER;
import static com.icicall.lukoil.superproject.db.views.JooqFields.TANKER_NAME_ENGLISH;
import static com.icicall.lukoil.superproject.db.views.JooqFields.VALUE;
import static org.jooq.impl.DSL.castNull;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.inline;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyChainsReportQueryImpl implements SupplyChainsReportQuery {

    Jooq jooq;

    @Override
    public List<SupplyChainReportDto> perform(@NonNull SupplyChainsSearchCriteria searchCriteria) {
        // Ищем подходящие под фильтры позиции актов.
        val basePositions = buildBasePositions(searchCriteria);

        // Ищем подходящие под фильтры списания.
        val baseShortages = buildBaseShortages(searchCriteria);

        // Получаем id уникальных Отгрузок / Излишков из отфильтрованных позиций и списаний.
        val baseShipmentsAndInventories = buildBaseShipmentsAndInventories(basePositions, baseShortages);

        // Получаем информацию для первых строк во всех группах (Отгрузка с НПЗ / Излишек).
        val initialRows = buildInitialRows(searchCriteria, baseShipmentsAndInventories);

        // Получаем id дополнительных Отгрузок / Излишков, попавших под фильтры,
        // но не присутствующих в первоначально отфильтрованных позициях.
        val additionalShipmentsAndInventories = buildAdditionalShipmentsAndInventories(initialRows);

        //  Получаем всевозможные комбинации Отгрузки / Излишка для построения их цепочек.
        val allShipmentsAndInventories =
                buildAllShipmentsAndInventories(baseShipmentsAndInventories, additionalShipmentsAndInventories);

        // Строим цепочки для каждой Отгрузки с НПЗ / Излишка.
        // В случае если нет необходимости показывать дочерние записи, строим цепочки
        // только для отгрузок / излишков с отфильтрованными позициями.
        // В случае если такая необходимость есть, строим цепочки
        // на основании всех позиций / излишков, попавших в выборку.
        val actsChain = searchCriteria.isShowChild()
                ? buildActsChain(allShipmentsAndInventories)
                : buildActsChain(baseShipmentsAndInventories);

        // Получаем списания связанные с каждой цепочкой актов.
        val shortagesChain = buildShortagesChain(actsChain);

        // Формируем только родительские позиции для подошедших по фильтру позиций актов.
        // Необходимо для отображения дочерних элементов при выставленном фильтре "Предыдущие записи - Показывать".
        val previousRecordsCte = searchCriteria.isShowPrevious()
                ? buildPreviousRecords(basePositions)
                : null;

        // Формируем только дочерние позиции для подошедших по фильтру позиций актов.
        // Необходимо для отображения дочерних элементов при выставленном фильтре "Дочерние записи - Показывать".
        val childRecordsCte = searchCriteria.isShowChild()
                ? buildChildRecords(basePositions)
                : null;

        // Добавляем к отфильтрованным позициям предыдущие и дочерние записи,
        // а также позиции из дополнительных отгрузок / излишков,
        // в случае если есть необходимость в их отображении.
        // Данное CTE необходимо для вывода всех необходимых элементов цепочки,
        // используется на этапе join'а с ней.
        val positions = buildPositions(basePositions,
                baseShortages,
                additionalShipmentsAndInventories,
                childRecordsCte,
                previousRecordsCte);

        // Добавляем к отфильтрованным списаниям, списания являющиеся дочерними для базовых актов,
        // а также являющиеся дочерними к дополнительным отгрузкам / излишкам.
        // Данное CTE необходимо для вывода всех необходимых элементов цепочки,
        // используется на этапе join'а с ней.
        val shortages = buildShortages(baseShortages, additionalShipmentsAndInventories, childRecordsCte);

        val cteList = List.of(basePositions,
                baseShortages,
                baseShipmentsAndInventories,
                initialRows,
                additionalShipmentsAndInventories,
                allShipmentsAndInventories,
                actsChain,
                shortagesChain,
                positions,
                shortages);

        val actionTypeConverter = new ActionTypeConverter();
        val approvalStatusConverter = new ApprovalStatusConverter();
        val transportationTypeConverter = new TransportationTypeConverter();
        val transferStatusConverter = new TransferStatusConverter();

        val actsQueryPart = buildActQueryPart(searchCriteria, actsChain, positions);
        val shipmentsAndInventoriesQueryPart = buildShipmentsAndInventoriesQueryPart(searchCriteria, initialRows);
        val shortagesQueryPart = buildShortagesQueryPart(searchCriteria, shortagesChain, shortages);

        val query = jooq.create()
                .with(cteList)
                .select()
                .from(actsQueryPart
                        .unionAll(shipmentsAndInventoriesQueryPart)
                        .unionAll(shortagesQueryPart))
                .orderBy(SHIPMENT_ID,
                        INVENTORY_POSITION_ID,
                        MAX_SHOULDER_NUMBER,
                        GROUP_NUMBER,
                        STEP,
                        DOCUMENT_DATE,
                        DOCUMENT_NUMBER);

        return query.fetch(record -> convert(record,
                actionTypeConverter,
                approvalStatusConverter,
                transportationTypeConverter,
                transferStatusConverter));
    }

    private static Select<Record> buildActQueryPart(@NonNull SupplyChainsSearchCriteria searchCriteria,
                                                    @NonNull CommonTableExpression<? extends Record> actsChain,
                                                    @NonNull CommonTableExpression<? extends Record> positions) {

        val currentRequestStatus = buildCurrentRequestStatus(actsChain.field(ACT_ID).cast(String.class),
                actsChain.field(TRANSSHIPMENT_ACTS.APPROVAL_STATUS_TIMESTAMP),
                TRANSSHIPMENT_ACT_INTEGRATION_REQUEST_STATUSES,
                DataFlow.ACTS);
        val defaultStatusValues = buildDefaultTransferStatusValues();
        val additionalDocumentsRequestStatus = buildAdditionalDocumentsRequestStatus(actsChain.field(ACT_ID),
                actsChain.field(TRANSSHIPMENT_ACTS.ADDITIONAL_DOCUMENTS_VERSION))
                .asTable("additional_documents_transfer_status");
        val additionalDocumentsTransferStatusField =
                getAdditionalDocumentsTransferStatusField(additionalDocumentsRequestStatus);

        val tankerName = TankerNamesView.getTankerNameByDate(actsChain.field(TRANSSHIPMENT_ACTS.TANKER_ID),
                actsChain.field(DOCUMENT_DATE));
        val shipped = buildShippedVolume(actsChain.field(ACT_ID),
                actsChain.field(SHIPMENT_ID),
                actsChain.field(INVENTORY_POSITION_ID));
        val remainsInfo = buildRemainsInfo(actsChain.field(POSITION_ID),
                actsChain.field(ACT_ID),
                shipped.field(VALUE),
                actsChain.field(SHIPMENT_ID),
                actsChain.field(INVENTORY_POSITION_ID));

        val deviationOrRemainder = buildDeviationOrRemainderField(actsChain.field(ACTION_TYPE),
                shipped.field(VALUE),
                remainsInfo.field(POSITION_REMAINS));

        val loadingOrdersInfo = buildLoadingOrdersInfo();
        val stampDatesInfo = buildStampDatesInfo();

        val previousDocumentNumberField = coalesce(actsChain.field(PREVIOUS_DOCUMENT_NUMBER), SHIPMENTS.WAYBILL_NUMBER,
                getInventoryNumber()).as(PREV_NUMBER);
        val previousDocumentDateField = coalesce(actsChain.field(PREVIOUS_DOCUMENT_DATE), getChainGroupDocDate())
                .as(PREV_DATE);

        return select(actsChain.field(POSITION_ID),
                castNull(UUID.class).as(SHORTAGE_ID),
                actsChain.field(SHIPMENT_ID),
                actsChain.field(INVENTORY_POSITION_ID),
                getChainGroupNumber().as(CHAIN_GROUP_NUMBER),
                getChainGroupDocNumber().as(CHAIN_GROUP_DOC_NUMBER),
                getChainGroupDocDate().as(CHAIN_GROUP_DOC_DATE),
                getContract().as(CONTRACT),
                getRefineryName().as(REFINERY_NAME),
                getMtrId().as(MTR_ID),
                getMtrName().as(MTR_NAME),
                actsChain.field(MAX_SHOULDER_NUMBER),
                getShoulderNumberField(actsChain).as(SHOULDER_NUMBER_STRING),
                // При группировке позиций (в случае их схлопывания), их номер группы (ранг) высчитывается
                // как максимальный ранг группируемых позиций максимального плеча,
                // чтобы отображать их в соответствующей группе.
                max(actsChain.field(GROUP_NUMBER))
                        .filterWhere(actsChain.field(SHOULDER_NUMBER)
                                .eq(actsChain.field(MAX_SHOULDER_NUMBER))).as(GROUP_NUMBER),
                // Шаг обозначает уровень рекурсии. Нужен для определения порядка актов в рамках одного ранга.
                // Высчитывается как максимальный шаг, так как при схлопывании
                // такие позиции должны отображаться на максимальном плече,
                // у которого по определению шаг наибольший среди группируемых.
                max(actsChain.field(STEP)).as(STEP),
                actsChain.field(ACT_ID),
                coalesce(currentRequestStatus.field(STATUS), defaultStatusValues.field(STATUS))
                        .as(TRANSFER_STATUS),
                additionalDocumentsTransferStatusField.as(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS),
                actsChain.field(APPROVAL_STATUS),
                actsChain.field(VALUE),
                OPERATION_POINT.ID.as(OPERATION_POINT_ID),
                OPERATION_POINT.NAME.as(OPERATION_POINT_NAME),
                DESTINATION_POINT.ID.as(DESTINATION_POINT_ID),
                DESTINATION_POINT.NAME.as(DESTINATION_POINT_NAME),
                actsChain.field(CUSTOM_CARGO_DECLARATION),
                actsChain.field(DOCUMENT_NUMBER),
                coalesce(tankerName.field(TANKER_NAME_ENGLISH),
                        actsChain.field(TRANSSHIPMENT_ACTS.VEHICLE_NUMBER))
                        .as(DOC_VEHICLE_NUMBER),
                deviationOrRemainder.as(DEVIATION_OR_REMAINDER),
                actsChain.field(DOCUMENT_DATE),
                SHIPMENT_CONDITIONS.ID,
                SHIPMENT_CONDITIONS.NAME,
                SHIPMENT_CONDITIONS.CODE,
                SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                actsChain.field(TYPE_NAME),
                actsChain.field(ACTION_TYPE),
                loadingOrdersInfo.field(LOADING_ORDERS),
                stampDatesInfo.field(STAMP_DATES),
                SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER.as(ROUTE_TELEGRAM_NUMBER),
                previousDocumentNumberField,
                previousDocumentDateField,
                actsChain.field(ACT_SALES_ORDER_ID),
                actsChain.field(ACT_SALES_ORDER_POSITION_ID),
                actsChain.field(TRANSSHIPMENT_ACTS.TANKER_ID).as(SC_TANKER_ID),
                actsChain.field(DELETED).as(DELETED),
                castNull(UUID.class).as(INVENTORY_ID),
                castNull(UUID.class).as(SHORTAGE_INVENTORY_POSITION_ID))
                .from(actsChain)
                .join(positions)
                    .on(actsChain.field(POSITION_ID).eq(positions.field(POSITION_ID)))
                .join(defaultStatusValues)
                    .on((defaultStatusValues.field(STATUS).eq(TransferStatus.UNAVAILABLE.name())
                                .and(actsChain.field(APPROVAL_STATUS).eq(ApprovalStatus.DRAFT.name())))
                            .or(defaultStatusValues.field(STATUS).eq(TransferStatus.ACTUAL_VERSION_NOT_SENT.name())
                                    .and(actsChain.field(APPROVAL_STATUS).notEqual(ApprovalStatus.DRAFT.name()))))
                .join(OPERATION_POINT)
                    .on(actsChain.field(TRANSSHIPMENT_ACTS.TRANSSHIPMENT_POINT_ID).eq(OPERATION_POINT.ID))
                .leftJoin(DESTINATION_POINT)
                    .on(actsChain.field(TRANSSHIPMENT_ACTS.DESTINATION_POINT_ID).eq(DESTINATION_POINT.ID))
                .leftJoin(SHIPMENTS)
                    .on(actsChain.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(actsChain.field(INVENTORY_POSITION_ID).eq(INVENTORY_POSITIONS.ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
                .leftJoin(SHIPMENT_CONDITIONS)
                    .on(actsChain.field(TRANSSHIPMENT_ACTS.SHIPMENT_CONDITION_ID).eq(SHIPMENT_CONDITIONS.ID))
                .leftJoin(PLAN_BATCHES)
                    .on(actsChain.field(PLAN_BATCH_ID).eq(PLAN_BATCHES.ID))
                .leftJoin(SHIPPING_DOCUMENTS)
                    .on(PLAN_BATCHES.SHIPPING_DOCUMENT_ID.eq(SHIPPING_DOCUMENTS.ID))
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
                .leftJoin(loadingOrdersInfo)
                    .on(actsChain.field(ACT_ID).eq(loadingOrdersInfo.field(ID)))
                .leftJoin(stampDatesInfo)
                    .on(actsChain.field(ACT_ID).eq(stampDatesInfo.field(ID)))
                .outerApply(currentRequestStatus)
                .outerApply(additionalDocumentsRequestStatus)
                .outerApply(tankerName)
                .outerApply(shipped)
                .outerApply(remainsInfo)
                .where(buildChainLinkTypesCondition(searchCriteria.getChainLinks(), TRANSSHIPMENT_ACT))
                .groupBy(actsChain.field(POSITION_ID),
                        actsChain.field(SHIPMENT_ID),
                        actsChain.field(INVENTORY_POSITION_ID),
                        CHAIN_GROUP_NUMBER,
                        CHAIN_GROUP_DOC_NUMBER,
                        CHAIN_GROUP_DOC_DATE,
                        DOC_VEHICLE_NUMBER,
                        shipped.field(VALUE),
                        DEVIATION_OR_REMAINDER,
                        MTR_ID,
                        MTR_NAME,
                        CONTRACT,
                        REFINERY_NAME,
                        MAX_SHOULDER_NUMBER,
                        actsChain.field(ACT_ID),
                        TRANSFER_STATUS,
                        ADDITIONAL_DOCUMENTS_TRANSFER_STATUS,
                        actsChain.field(APPROVAL_STATUS),
                        actsChain.field(VALUE),
                        OPERATION_POINT.ID,
                        OPERATION_POINT.NAME,
                        DESTINATION_POINT.ID,
                        DESTINATION_POINT.NAME,
                        CUSTOM_CARGO_DECLARATION,
                        DOCUMENT_NUMBER,
                        DOCUMENT_DATE,
                        SHIPMENT_CONDITIONS.ID,
                        SHIPMENT_CONDITIONS.NAME,
                        SHIPMENT_CONDITIONS.CODE,
                        SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE,
                        TYPE_NAME,
                        ACTION_TYPE,
                        loadingOrdersInfo.field(LOADING_ORDERS),
                        stampDatesInfo.field(STAMP_DATES),
                        SHIPPING_DOCUMENTS.ROUTE_TELEGRAM_NUMBER,
                        PREV_NUMBER,
                        PREV_DATE,
                        ACT_SALES_ORDER_ID,
                        ACT_SALES_ORDER_POSITION_ID,
                        SC_TANKER_ID,
                        actsChain.field(DELETED))
                .having(buildCondition(searchCriteria,
                        getShoulderNumberField(actsChain)));
    }

    private static Select<Record> buildShipmentsAndInventoriesQueryPart(
            @NonNull SupplyChainsSearchCriteria searchCriteria,
            @NonNull CommonTableExpression<? extends Record> initialRows) {

        val defaultShoulderNumberField = inline(DEFAULT_SHOULDER_NUMBER).cast(String.class);
        val deleted = initialRows.field(DELETED);

        return select(inline((UUID) null),
                inline((UUID) null),
                initialRows.field(SHIPMENT_ID),
                initialRows.field(INVENTORY_POSITION_ID),
                initialRows.field(CHAIN_GROUP_NUMBER).as(CHAIN_GROUP_NUMBER),
                initialRows.field(CHAIN_GROUP_DOC_NUMBER).as(CHAIN_GROUP_DOC_NUMBER),
                initialRows.field(CHAIN_GROUP_DOC_DATE).as(CHAIN_GROUP_DOC_DATE),
                initialRows.field(CONTRACT),
                initialRows.field(REFINERY_NAME),
                initialRows.field(MTR_ID),
                initialRows.field(MTR_NAME),
                inline(DEFAULT_SHOULDER_NUMBER),
                defaultShoulderNumberField,
                inline(DEFAULT_GROUP_NUMBER),
                inline(DEFAULT_STEP),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((UUID) null),
                initialRows.field(VALUE),
                initialRows.field(OPERATION_POINT_ID),
                initialRows.field(OPERATION_POINT_NAME),
                initialRows.field(DESTINATION_POINT_ID),
                initialRows.field(DESTINATION_POINT_NAME),
                initialRows.field(CUSTOM_CARGO_DECLARATION),
                initialRows.field(DOCUMENT_NUMBER),
                initialRows.field(DOC_VEHICLE_NUMBER),
                when(deleted, castNull(BigDecimal.class))
                        .otherwise(initialRows.field(DEVIATION_OR_REMAINDER))
                        .as(DEVIATION_OR_REMAINDER),
                initialRows.field(DOCUMENT_DATE),
                initialRows.field(SHIPMENT_CONDITIONS.ID),
                initialRows.field(SHIPMENT_CONDITIONS.NAME),
                initialRows.field(SHIPMENT_CONDITIONS.CODE),
                initialRows.field(SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                initialRows.field(ROUTE_TELEGRAM_NUMBER),
                inline((String) null),
                inline((LocalDate) null),
                inline((UUID) null),
                inline((UUID) null),
                initialRows.field(SC_TANKER_ID),
                deleted,
                initialRows.field(INVENTORY_ID).as(INVENTORY_ID),
                inline((UUID) null))
                .from(initialRows)
                .where(buildCondition(searchCriteria, defaultShoulderNumberField)
                        .and(buildChainLinkTypesCondition(searchCriteria.getChainLinks(),
                                initialRows.field(SHIPMENT_ID),
                                initialRows.field(INVENTORY_POSITION_ID))));
    }

    private static Select<Record> buildShortagesQueryPart(
            @NonNull SupplyChainsSearchCriteria searchCriteria,
            @NonNull CommonTableExpression<? extends Record> shortagesChain,
            @NonNull CommonTableExpression<? extends Record> shortages) {

        return select(inline((UUID) null),
                shortagesChain.field(SHORTAGE_ID),
                shortagesChain.field(SHIPMENT_ID),
                shortagesChain.field(INVENTORY_POSITION_ID),
                getChainGroupNumber().as(CHAIN_GROUP_NUMBER),
                getChainGroupDocNumber().as(CHAIN_GROUP_DOC_NUMBER),
                getChainGroupDocDate().as(CHAIN_GROUP_DOC_DATE),
                getContract().as(CONTRACT),
                getRefineryName().as(REFINERY_NAME),
                getMtrId().as(MTR_ID),
                getMtrName().as(MTR_NAME),
                shortagesChain.field(MAX_SHOULDER_NUMBER),
                getShoulderNumberField(shortagesChain),
                max(shortagesChain.field(GROUP_NUMBER))
                        .filterWhere(shortagesChain.field(SHOULDER_NUMBER)
                                .eq(shortagesChain.field(MAX_SHOULDER_NUMBER))).as(GROUP_NUMBER),
                max(shortagesChain.field(STEP)).as(STEP),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((UUID) null),
                shortagesChain.field(VALUE),
                OPERATION_POINT.ID.as(OPERATION_POINT_ID),
                OPERATION_POINT.NAME.as(OPERATION_POINT_NAME),
                inline((UUID) null),
                inline((String) null),
                inline((String) null),
                getInventoryNumber(SHORTAGE_INV, SHORTAGE_INV_POS).as(DOCUMENT_NUMBER),
                inline((String) null),
                inline((BigDecimal) null),
                SHORTAGE_INV.DATE.as(DOCUMENT_DATE),
                inline((UUID) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                inline((String) null),
                shortagesChain.field(PREV_NUMBER).as(PREV_NUMBER),
                shortagesChain.field(PREV_DATE).as(PREV_DATE),
                inline((UUID) null),
                inline((UUID) null),
                inline((UUID) null),
                shortagesChain.field(DELETED).as(DELETED),
                shortagesChain.field(INVENTORY_ID).as(INVENTORY_ID),
                shortagesChain.field(SHORTAGE_INVENTORY_POSITION_ID).as(SHORTAGE_INVENTORY_POSITION_ID))
                .from(shortagesChain)
                .join(shortages)
                    .on(shortagesChain.field(SHORTAGE_ID).eq(shortages.field(SHORTAGE_ID)))
                .join(SHORTAGE_ALLOCATIONS)
                    .on(shortagesChain.field(SHORTAGE_ID).eq(SHORTAGE_ALLOCATIONS.ID))
                .join(SHORTAGE_INV_POS)
                    .on(SHORTAGE_ALLOCATIONS.INVENTORY_POSITION_ID.eq(SHORTAGE_INV_POS.ID))
                .join(SHORTAGE_INV)
                    .on(SHORTAGE_INV_POS.INVENTORY_ID.eq(SHORTAGE_INV.ID))
                .join(OPERATION_POINT)
                    .on(SHORTAGE_INV.TRANSSHIPMENT_POINT_ID.eq(OPERATION_POINT.ID))
                .leftJoin(SHIPMENTS)
                    .on(shortagesChain.field(SHIPMENT_ID).eq(SHIPMENTS.ID))
                .leftJoin(INVENTORY_POSITIONS)
                    .on(shortagesChain.field(INVENTORY_POSITION_ID).eq(INVENTORY_POSITIONS.ID))
                .leftJoin(INVENTORIES)
                    .on(INVENTORY_POSITIONS.INVENTORY_ID.eq(INVENTORIES.ID))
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
                .where(buildChainLinkTypesCondition(searchCriteria.getChainLinks(), INVENTORY_ACT))
                .groupBy(shortagesChain.field(SHORTAGE_ID),
                        shortagesChain.field(SHIPMENT_ID),
                        shortagesChain.field(INVENTORY_POSITION_ID),
                        CHAIN_GROUP_NUMBER,
                        CHAIN_GROUP_DOC_NUMBER,
                        CHAIN_GROUP_DOC_DATE,
                        CONTRACT,
                        REFINERY_NAME,
                        MTR_ID,
                        MTR_NAME,
                        MAX_SHOULDER_NUMBER,
                        OPERATION_POINT.ID,
                        OPERATION_POINT.NAME,
                        shortagesChain.field(VALUE),
                        DOCUMENT_NUMBER,
                        DOCUMENT_DATE,
                        PREV_NUMBER,
                        PREV_DATE,
                        shortagesChain.field(DELETED),
                        shortagesChain.field(INVENTORY_ID),
                        shortagesChain.field(SHORTAGE_INVENTORY_POSITION_ID))
                .having(buildCondition(searchCriteria,
                        getShoulderNumberField(shortagesChain)));
    }

    /**
     * Построение условия для основного результирующего запроса.
     */
    private static Condition buildCondition(@NonNull SupplyChainsSearchCriteria searchCriteria,
                                            Field<String> shoulderNumber) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getShoulderNumber())) {
            condition = condition.and(shoulderNumber.eq(searchCriteria.getShoulderNumber()));
        }

        return condition;
    }

    private SupplyChainReportDto convert(Record record,
                                         ActionTypeConverter actionTypeConverter,
                                         ApprovalStatusConverter approvalStatusConverter,
                                         TransportationTypeConverter transportationTypeConverter,
                                         TransferStatusConverter transferStatusConverter) {
        ChainGroupDto chainGroup = buildChainGroup(record);
        TransshipmentActTypeDto actType = buildTransshipmentActType(record, actionTypeConverter);
        ChainOperation chainOperation = resolveOperation(record, actType.getActionType());
        ShipmentConditionDto shipmentCondition = buildShipmentCondition(record, transportationTypeConverter);

        BigDecimal volume = record.get(VALUE);
        BigDecimal deviationOrRemainder = record.get(DEVIATION_OR_REMAINDER);
        BigDecimal deviationOrRemainderPercent = deviationOrRemainder != null
                ? calculateDrainDeviationPercent(deviationOrRemainder, volume)
                : null;

        RouteNodeDto operationPoint = record.get(OPERATION_POINT_ID) != null
                ? RouteNodeDto.builder()
                    .id(record.get(OPERATION_POINT_ID))
                    .name(record.get(OPERATION_POINT_NAME))
                    .build()
                : null;

        RouteNodeDto destinationPoint = record.get(DESTINATION_POINT_ID) != null
                ? RouteNodeDto.builder()
                    .id(record.get(DESTINATION_POINT_ID))
                    .name(record.get(DESTINATION_POINT_NAME))
                    .build()
                : null;

        LocalDate previousDocumentDate = record.get(PREV_DATE);

        DocumentInfo previousDocument = previousDocumentDate != null
                ? new DocumentInfoImpl(record.get(PREV_NUMBER), previousDocumentDate)
                : null;

        UUID inventoryPositionId = chainOperation == ChainOperation.SHORTAGE
                ? record.get(SHORTAGE_INVENTORY_POSITION_ID)
                : record.get(INVENTORY_POSITION_ID);

        return SupplyChainReportDto.builder()
                .chainGroup(chainGroup)
                .shoulderNumber(record.get(MAX_SHOULDER_NUMBER))
                .shoulderNumberString(record.get(SHOULDER_NUMBER_STRING))
                .chainOperation(chainOperation)
                .transferStatus(record.get(TRANSFER_STATUS, transferStatusConverter))
                .additionalDocumentsTransferStatus(
                        record.get(ADDITIONAL_DOCUMENTS_TRANSFER_STATUS, transferStatusConverter))
                .approvalStatus(record.get(APPROVAL_STATUS, approvalStatusConverter))
                .actId(record.get(ACT_ID))
                .positionId(record.get(POSITION_ID))
                .shortageId(record.get(SHORTAGE_ID))
                .inventoryPositionId(inventoryPositionId)
                .inventoryId(record.get(INVENTORY_ID))
                .documentDate(record.get(DOCUMENT_DATE))
                .documentNumber(record.get(DOCUMENT_NUMBER))
                .vehicleNumber(record.get(DOC_VEHICLE_NUMBER))
                .volume(volume)
                .deviationOrRemainder(deviationOrRemainder)
                .deviationOrRemainderPercent(deviationOrRemainderPercent)
                .operationPoint(operationPoint)
                .destinationPoint(destinationPoint)
                .customsCargoDeclaration(record.get(CUSTOM_CARGO_DECLARATION))
                .shipmentCondition(shipmentCondition)
                .actType(actType)
                .loadingOrdersInfo(collectLoadingOrdersInfo(record))
                .stampDatesInfo(record.get(STAMP_DATES))
                .routeTelegramNumber(record.get(ROUTE_TELEGRAM_NUMBER))
                .previousDocument(previousDocument)
                .salesOrderId(record.get(ACT_SALES_ORDER_ID))
                .salesOrderPositionsId(record.get(ACT_SALES_ORDER_POSITION_ID))
                .tankerId(record.get(SC_TANKER_ID))
                .deleted(record.get(DELETED))
                .build();
    }

    private ChainGroupDto buildChainGroup(Record record) {
        UUID shipmentId = record.get(SHIPMENT_ID);
        UUID inventoryPositionId = record.get(INVENTORY_POSITION_ID);

        boolean isShipment = shipmentId != null;

        UUID id = isShipment
                ? shipmentId
                : inventoryPositionId;

        ChainGroupOperation chainGroupOperation = isShipment
                ? ChainGroupOperation.REFINERY_SHIPMENT
                : ChainGroupOperation.SURPLUS;

        return ChainGroupDto.builder()
                .id(id)
                .chainGroupOperation(chainGroupOperation)
                .number(record.get(CHAIN_GROUP_NUMBER))
                .documentNumber(record.get(CHAIN_GROUP_DOC_NUMBER))
                .documentDate(record.get(CHAIN_GROUP_DOC_DATE))
                .contractNumber(record.get(CONTRACT))
                .refineryName(record.get(REFINERY_NAME))
                .mtrId(record.get(MTR_ID))
                .mtrName(record.get(MTR_NAME))
                .build();
    }

    private ShipmentConditionDto buildShipmentCondition(Record record,
                                                        TransportationTypeConverter converter) {
        return ShipmentConditionDto.builder()
                .id(record.get(SHIPMENT_CONDITIONS.ID))
                .name(record.get(SHIPMENT_CONDITIONS.NAME))
                .code(record.get(SHIPMENT_CONDITIONS.CODE))
                .transportationType(record.get(SHIPMENT_CONDITIONS.TRANSPORTATION_TYPE, converter))
                .build();
    }

    private TransshipmentActTypeDto buildTransshipmentActType(Record record, ActionTypeConverter converter) {
        return TransshipmentActTypeDto.builder()
                .name(record.get(TYPE_NAME))
                .actionType(record.get(ACTION_TYPE, converter))
                .build();
    }

    private ChainOperation resolveOperation(Record record, ActionType actionType) {
        if (actionType != null) {
            return actionType == ActionType.RECEIPT
                    ? ChainOperation.RECEIPT
                    : ChainOperation.DISPATCH;
        }

        if (record.get(SHORTAGE_ID) != null) {
            return ChainOperation.SHORTAGE;
        }

        return record.get(SHIPMENT_ID) != null
                ? ChainOperation.DISPATCH
                : ChainOperation.SURPLUS;
    }
}
