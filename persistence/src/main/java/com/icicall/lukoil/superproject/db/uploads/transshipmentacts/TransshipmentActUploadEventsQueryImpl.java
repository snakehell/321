package com.icicall.lukoil.superproject.db.uploads.transshipmentacts;

import com.icicall.lukoil.superproject.application.uploads.transshipmentacts.TransshipmentActUploadEventsQuery;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.TransshipmentActUploadEventDto;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.UploadDocumentStatusConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTY_ROLES;
import static com.icicall.lukoil.superproject.db.Tables.INSPECTOR_PERMISSIONS;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_UPLOADS;
import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_CONFIGURATIONS;
import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_DOCUMENT_CONTENTS;
import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_DOCUMENT_EVENTS;
import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_DOCUMENT_STAGES;
import static org.jooq.impl.DSL.asterisk;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActUploadEventsQueryImpl implements TransshipmentActUploadEventsQuery {
    Jooq jooq;

    @Override
    public List<TransshipmentActUploadEventDto> perform(SearchCriteria searchCriteria) {
        val parsingStage = UPLOAD_DOCUMENT_STAGES.as("parsing_stage");
        val processingStage = UPLOAD_DOCUMENT_STAGES.as("processing_stage");
        val savingStage = UPLOAD_DOCUMENT_STAGES.as("saving_stage");
        val processingTimestampField = coalesce(processingStage.END_TIMESTAMP, parsingStage.END_TIMESTAMP);
        val processingTimestamp = field("processing_timestamp", LocalDateTime.class);
        val configurationName = field("configuration_name", String.class);
        val uploadDocumentStatusConverter = new UploadDocumentStatusConverter();

        return jooq.create()
                .select(UPLOAD_DOCUMENT_EVENTS.ID,
                        UPLOAD_DOCUMENT_EVENTS.FILE_NAME,
                        coalesce(UPLOAD_CONFIGURATIONS.DISPLAY_NAME, UPLOAD_CONFIGURATIONS.NAME).as(configurationName),
                        UPLOAD_DOCUMENT_EVENTS.PROCESSED_USERNAME,
                        processingTimestampField.as(processingTimestamp),
                        savingStage.END_TIMESTAMP,
                        parsingStage.STATUS,
                        processingStage.STATUS,
                        savingStage.STATUS,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_DOCUMENT_HEADER_ID)
                .from(UPLOAD_DOCUMENT_EVENTS)
                .leftJoin(UPLOAD_CONFIGURATIONS)
                    .on(UPLOAD_CONFIGURATIONS.ID.eq(UPLOAD_DOCUMENT_EVENTS.UPLOAD_CONFIGURATION_ID))
                .leftJoin(parsingStage)
                    .on(parsingStage.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                            .and(parsingStage.TYPE.eq(UploadDocumentStageType.PARSING.name())))
                .leftJoin(processingStage)
                    .on(processingStage.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                            .and(processingStage.TYPE.eq(UploadDocumentStageType.PROCESSING.name())))
                .leftJoin(savingStage)
                    .on(savingStage.UPLOAD_DOCUMENT_EVENT_ID.eq(UPLOAD_DOCUMENT_EVENTS.ID)
                            .and(savingStage.TYPE.eq(UploadDocumentStageType.SAVING.name())))
                .where(buildCondition(searchCriteria, processingTimestampField, savingStage.END_TIMESTAMP))
                .fetch(row -> TransshipmentActUploadEventDto.builder()
                        .id(row.get(UPLOAD_DOCUMENT_EVENTS.ID))
                        .fileName(row.get(UPLOAD_DOCUMENT_EVENTS.FILE_NAME))
                        .uploadConfiguration(row.get(configurationName))
                        .uploadUsername(row.get(UPLOAD_DOCUMENT_EVENTS.PROCESSED_USERNAME))
                        .processedTimestamp(row.get(processingTimestamp))
                        .uploadTimestamp(row.get(savingStage.END_TIMESTAMP))
                        .parsingStatus(row.get(parsingStage.STATUS, uploadDocumentStatusConverter))
                        .processingStatus(row.get(processingStage.STATUS, uploadDocumentStatusConverter))
                        .savingStatus(row.get(savingStage.STATUS, uploadDocumentStatusConverter))
                        .uploadDocumentHeaderId(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_DOCUMENT_HEADER_ID))
                        .build());
    }

    private Condition buildCondition(SearchCriteria searchCriteria,
                                     Field<LocalDateTime> processingTimestamp,
                                     Field<LocalDateTime> savingTimestamp) {
        val userCompanyCode = searchCriteria.getUserCompanyCode();

        Condition userCompanyInspector = exists(select(asterisk())
                .from(COUNTERPARTIES)
                .join(COUNTERPARTY_ROLES).on(COUNTERPARTIES.ID.eq(COUNTERPARTY_ROLES.COUNTERPARTY_ID))
                .where(COUNTERPARTIES.CODE.eq(userCompanyCode)
                        .and(COUNTERPARTY_ROLES.ROLE.eq(Role.INSPECTOR.name()))));

        Condition inspectorHasPermissions = exists(select(asterisk())
                .from(COUNTERPARTIES)
                .join(INSPECTOR_PERMISSIONS).on(COUNTERPARTIES.ID.eq(INSPECTOR_PERMISSIONS.INSPECTOR_ID))
                .where(COUNTERPARTIES.CODE.eq(userCompanyCode)));

        Condition condition = UPLOAD_DOCUMENT_EVENTS.DATA_TYPE.eq(DataType.TRANSSHIPMENT_ACT_UPLOADS.name())
                .and(not(userCompanyInspector)
                        .or(inspectorHasPermissions.and(
                                UPLOAD_DOCUMENT_EVENTS.UPLOAD_USER_COMPANY_CODE.eq(userCompanyCode))));

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val searchTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate().strip());
            condition = condition.and(UPLOAD_DOCUMENT_EVENTS.FILE_NAME.likeIgnoreCase(searchTemplate));
        }

        if (searchCriteria.getProcessedFrom() != null) {
            val processedFrom = searchCriteria.getProcessedFrom().atStartOfDay();
            condition = condition.and(processingTimestamp.ge(processedFrom));
        }

        if (searchCriteria.getProcessedTo() != null) {
            val processedTo = searchCriteria.getProcessedTo().plusDays(1).atStartOfDay();
            condition = condition.and(processingTimestamp.lt(processedTo));
        }

        if (searchCriteria.getUploadFrom() != null) {
            val uploadFrom = searchCriteria.getUploadFrom().atStartOfDay();
            condition = condition.and(savingTimestamp.ge(uploadFrom));
        }

        if (searchCriteria.getUploadTo() != null) {
            val uploadTo = searchCriteria.getUploadTo().plusDays(1).atStartOfDay();
            condition = condition.and(savingTimestamp.lt(uploadTo));
        }

        if (searchCriteria.getUploadConfigurationId() != null) {
            condition = condition.and(UPLOAD_CONFIGURATIONS.ID.eq(searchCriteria.getUploadConfigurationId()));
        }

        List<UploadStatus> eventStatusesCriteria = searchCriteria.getEventStatuses();
        if (!CollectionUtils.isEmpty(eventStatusesCriteria)) {
            List<String> eventStatuses = eventStatusesCriteria.stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(UPLOAD_DOCUMENT_EVENTS.STATUS.in(eventStatuses));
        }
        if (StringUtils.hasText(searchCriteria.getDataTemplate())) {
            val dataTemplate = QueryUtils.getPatternToLikeCondition(searchCriteria.getDataTemplate());

            condition = condition.and(buildDataTemplateCondition(dataTemplate));
        }

        return condition;
    }

    private Condition buildDataTemplateCondition(String dataTemplate) {
        return exists(selectOne()
                .from(TRANSSHIPMENT_ACT_UPLOADS)
                .join(UPLOAD_DOCUMENT_CONTENTS).on(UPLOAD_DOCUMENT_CONTENTS.ID.eq(TRANSSHIPMENT_ACT_UPLOADS.ID))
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
    }
}
