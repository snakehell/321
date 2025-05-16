package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventsQuery;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.DataTypeConverter;
import com.icicall.lukoil.superproject.db.converters.UploadDocumentSourceConverter;
import com.icicall.lukoil.superproject.db.converters.UploadDocumentStatusConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.tables.TnOrders.TN_ORDERS;
import static com.icicall.lukoil.superproject.db.tables.TnPaymentAssignmentDocuments.TN_PAYMENT_ASSIGNMENT_DOCUMENTS;
import static com.icicall.lukoil.superproject.db.tables.TnRouteTelegramReceipts.TN_ROUTE_TELEGRAM_RECEIPTS;
import static com.icicall.lukoil.superproject.db.tables.TnRouteTelegramReconciliations.TN_ROUTE_TELEGRAM_RECONCILIATIONS;
import static com.icicall.lukoil.superproject.db.tables.TnServicePayments.TN_SERVICE_PAYMENTS;
import static com.icicall.lukoil.superproject.db.tables.TnServices.TN_SERVICES;
import static com.icicall.lukoil.superproject.db.tables.TnTariffSections.TN_TARIFF_SECTIONS;
import static com.icicall.lukoil.superproject.db.tables.TransshipmentActUploads.TRANSSHIPMENT_ACT_UPLOADS;
import static com.icicall.lukoil.superproject.db.tables.UploadDocumentContents.UPLOAD_DOCUMENT_CONTENTS;
import static com.icicall.lukoil.superproject.db.tables.UploadDocumentEvents.UPLOAD_DOCUMENT_EVENTS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventsQueryImpl implements UploadDocumentEventsQuery {
    Jooq jooq;

    @Override
    public List<UploadDocumentEventDto> perform(SearchCriteria searchCriteria) {
        val dataTypeConverter = new DataTypeConverter();
        val uploadDocumentStatusConverter = new UploadDocumentStatusConverter();
        val uploadDocumentSourceConverter = new UploadDocumentSourceConverter();

        return jooq.create()
                .select(UPLOAD_DOCUMENT_EVENTS.ID,
                        UPLOAD_DOCUMENT_EVENTS.FILE_NAME,
                        UPLOAD_DOCUMENT_EVENTS.CONTENT_TYPE,
                        UPLOAD_DOCUMENT_EVENTS.SIZE,
                        UPLOAD_DOCUMENT_EVENTS.DESCRIPTION,
                        UPLOAD_DOCUMENT_EVENTS.DATA_TYPE,
                        UPLOAD_DOCUMENT_EVENTS.STATUS,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_USERNAME,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_USER_COMPANY_CODE,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_TIMESTAMP,
                        UPLOAD_DOCUMENT_EVENTS.PROCESSED_USERNAME,
                        UPLOAD_DOCUMENT_EVENTS.PROCESSED_TIMESTAMP,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_DOCUMENT_HEADER_ID,
                        UPLOAD_DOCUMENT_EVENTS.SOURCE,
                        UPLOAD_DOCUMENT_EVENTS.SOURCE_HOST,
                        UPLOAD_DOCUMENT_EVENTS.SOURCE_DOCUMENT_ID,
                        UPLOAD_DOCUMENT_EVENTS.SUSPENDED)
                .from(UPLOAD_DOCUMENT_EVENTS)
                .where(buildCondition(searchCriteria))
                .fetch(row -> UploadDocumentEventDto.builder()
                        .id(row.get(UPLOAD_DOCUMENT_EVENTS.ID))
                        .fileName(row.get(UPLOAD_DOCUMENT_EVENTS.FILE_NAME))
                        .contentType(row.get(UPLOAD_DOCUMENT_EVENTS.CONTENT_TYPE))
                        .size(row.get(UPLOAD_DOCUMENT_EVENTS.SIZE))
                        .description(row.get(UPLOAD_DOCUMENT_EVENTS.DESCRIPTION))
                        .dataType(row.get(UPLOAD_DOCUMENT_EVENTS.DATA_TYPE, dataTypeConverter))
                        .status(row.get(UPLOAD_DOCUMENT_EVENTS.STATUS, uploadDocumentStatusConverter))
                        .uploadUsername(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_USERNAME))
                        .uploadUserCompanyCode(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_USER_COMPANY_CODE))
                        .uploadTimestamp(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_TIMESTAMP))
                        .processedUsername(row.get(UPLOAD_DOCUMENT_EVENTS.PROCESSED_USERNAME))
                        .processedTimestamp(row.get(UPLOAD_DOCUMENT_EVENTS.PROCESSED_TIMESTAMP))
                        .uploadDocumentHeaderId(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_DOCUMENT_HEADER_ID))
                        .source(row.get(UPLOAD_DOCUMENT_EVENTS.SOURCE, uploadDocumentSourceConverter))
                        .sourceHost(row.get(UPLOAD_DOCUMENT_EVENTS.SOURCE_HOST))
                        .sourceDocumentId(row.get(UPLOAD_DOCUMENT_EVENTS.SOURCE_DOCUMENT_ID))
                        .suspended(row.get(UPLOAD_DOCUMENT_EVENTS.SUSPENDED))
                        .build());
    }

    private Condition buildCondition(SearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val searchTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate().strip());
            condition = condition.and(UPLOAD_DOCUMENT_EVENTS.FILE_NAME.likeIgnoreCase(searchTemplate));
        }
        if (searchCriteria.getUploadFrom() != null) {
            val uploadFrom = searchCriteria.getUploadFrom().atStartOfDay();
            condition = condition.and(
                    UPLOAD_DOCUMENT_EVENTS.UPLOAD_TIMESTAMP.ge(uploadFrom));
        }
        if (searchCriteria.getUploadTo() != null) {
            val uploadTo = searchCriteria.getUploadTo().plusDays(1).atStartOfDay();
            condition = condition.and(
                    UPLOAD_DOCUMENT_EVENTS.UPLOAD_TIMESTAMP.lt(uploadTo));
        }
        if (searchCriteria.getProcessedFrom() != null) {
            val processedFrom = searchCriteria.getProcessedFrom().atStartOfDay();
            condition = condition.and(
                    UPLOAD_DOCUMENT_EVENTS.PROCESSED_TIMESTAMP.ge(processedFrom));
        }
        if (searchCriteria.getProcessedTo() != null) {
            val processedTo = searchCriteria.getProcessedTo().plusDays(1).atStartOfDay();
            condition = condition.and(
                    UPLOAD_DOCUMENT_EVENTS.PROCESSED_TIMESTAMP.lt(processedTo));
        }
        if (searchCriteria.getDataType() != null) {
            condition = condition.and(UPLOAD_DOCUMENT_EVENTS.DATA_TYPE.eq(searchCriteria.getDataType().name()));

            if (StringUtils.hasText(searchCriteria.getDataTemplate())) {
                val dataTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getDataTemplate());

                condition = condition.and(buildDataTemplateCondition(dataTemplate, searchCriteria.getDataType()));
            }
        }

        List<UploadStatus> eventStatusesCriteria = searchCriteria.getEventStatuses();
        if (!CollectionUtils.isEmpty(eventStatusesCriteria)) {
            List<String> eventStatuses = eventStatusesCriteria.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(UPLOAD_DOCUMENT_EVENTS.STATUS.in(eventStatuses));
        }

        return condition;
    }

    private Condition buildDataTemplateCondition(String dataTemplate, DataType dataType) {
        Condition condition;

        switch (dataType) {
            case TN_ORDERS:
                condition = exists(selectOne()
                        .from(TN_ORDERS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_ORDERS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_ORDERS.ORDERNUM.likeIgnoreCase(dataTemplate)
                                        .or(TN_ORDERS.PAYORDER.likeIgnoreCase(dataTemplate))
                                        .or(TN_ORDERS.NUMMP.likeIgnoreCase(dataTemplate))
                                        .or(TN_ORDERS.STATUS.likeIgnoreCase(dataTemplate)))));
                break;

            case TN_TARIFF_SECTIONS:
                condition = exists(selectOne()
                        .from(TN_TARIFF_SECTIONS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_TARIFF_SECTIONS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_TARIFF_SECTIONS.AOMNNAME.likeIgnoreCase(dataTemplate)
                                        .or(TN_TARIFF_SECTIONS.SECNAME.likeIgnoreCase(dataTemplate)))));
                break;

            case TN_SERVICE:
                condition = exists(selectOne()
                        .from(TN_SERVICES)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_SERVICES.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_SERVICES.AOMNNAME.likeIgnoreCase(dataTemplate))));
                break;

            case TN_SERVICE_PAYMENTS:
                condition = exists(selectOne()
                        .from(TN_SERVICE_PAYMENTS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_SERVICE_PAYMENTS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_SERVICE_PAYMENTS.FINNAME.likeIgnoreCase(dataTemplate))));
                break;

            case TN_PAYMENT_DOCUMENT:
                condition = exists(selectOne()
                        .from(TN_PAYMENT_ASSIGNMENT_DOCUMENTS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_PAYMENT_ASSIGNMENT_DOCUMENTS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_PAYMENT_ASSIGNMENT_DOCUMENTS.ZPPAYNUM.likeIgnoreCase(dataTemplate))));
                break;

            case TN_ROUTE_TELEGRAM_RECEIPTS:
                condition = exists(selectOne()
                        .from(TN_ROUTE_TELEGRAM_RECEIPTS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_ROUTE_TELEGRAM_RECEIPTS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_ROUTE_TELEGRAM_RECEIPTS.ROUTE_TELEGRAM.likeIgnoreCase(dataTemplate)
                                        .or(TN_ROUTE_TELEGRAM_RECEIPTS.RECEIPT_ACT_NUMBER
                                                .likeIgnoreCase(dataTemplate)))));
                break;

            case TN_ROUTE_TELEGRAM_RECONCILIATION:
                condition = exists(selectOne()
                        .from(TN_ROUTE_TELEGRAM_RECONCILIATIONS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TN_ROUTE_TELEGRAM_RECONCILIATIONS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TN_ROUTE_TELEGRAM_RECONCILIATIONS.ROUTE_TELEGRAM.likeIgnoreCase(dataTemplate))));
                break;

            case TRANSSHIPMENT_ACT_UPLOADS:
                condition = exists(selectOne()
                        .from(TRANSSHIPMENT_ACT_UPLOADS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TRANSSHIPMENT_ACT_UPLOADS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TRANSSHIPMENT_ACT_UPLOADS.WAYBILL_NUMBER.likeIgnoreCase(dataTemplate)
                                        .or(TRANSSHIPMENT_ACT_UPLOADS.VEHICLE_NUMBER.likeIgnoreCase(dataTemplate))
                                        .or(TRANSSHIPMENT_ACT_UPLOADS.DRAIN_ACT_NUMBER.likeIgnoreCase(dataTemplate))
                                        .or(TRANSSHIPMENT_ACT_UPLOADS.CUSTOMS_CARGO_DECLARATION
                                                .likeIgnoreCase(dataTemplate))
                                        .or(TRANSSHIPMENT_ACT_UPLOADS.LOADING_ACT_NUMBER_DATA
                                                .likeIgnoreCase(dataTemplate))
                                        .or(TRANSSHIPMENT_ACT_UPLOADS.LOADING_VEHICLE_NUMBER
                                                .likeIgnoreCase(dataTemplate)))));
                break;

            case MIGRATION_TRANSSHIPMENT_ACT_UPLOADS:
                condition = exists(selectOne()
                        .from(TRANSSHIPMENT_ACT_UPLOADS)
                        .join(UPLOAD_DOCUMENT_CONTENTS)
                                .on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TRANSSHIPMENT_ACT_UPLOADS.ID))
                        .where(UPLOAD_DOCUMENT_CONTENTS.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                                .and(TRANSSHIPMENT_ACT_UPLOADS.CUSTOMS_CARGO_DECLARATION.likeIgnoreCase(dataTemplate)
                                        .or(TRANSSHIPMENT_ACT_UPLOADS.SHIPMENT_CODE.likeIgnoreCase(dataTemplate)))));
                break;

            default: condition = noCondition();
        }

        return condition;
    }
}
