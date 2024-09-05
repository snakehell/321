package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventsToImportQuery;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventSource;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.DataTypeConverter;
import com.icicall.lukoil.superproject.db.converters.UploadDocumentSourceConverter;
import com.icicall.lukoil.superproject.db.converters.UploadDocumentStatusConverter;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.tables.UploadDocumentEvents.UPLOAD_DOCUMENT_EVENTS;
import static org.jooq.impl.DSL.when;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventsToImportQueryImpl implements UploadDocumentEventsToImportQuery {
    Jooq jooq;

    @Override
    public List<UploadDocumentEventDto> perform(@NotNull Collection<DataType> dataTypes) {
        val dataTypeConverter = new DataTypeConverter();
        val uploadDocumentStatusConverter = new UploadDocumentStatusConverter();
        val uploadDocumentSourceConverter = new UploadDocumentSourceConverter();
        val requiredDataTypes = dataTypes.stream()
                .map(DataType::name)
                .collect(Collectors.toList());
        val requiredStatuses = List.of(UploadDocumentEventStatus.PARSED.name(),
                UploadDocumentEventStatus.PROCESSING_ERROR.name());
        val fptRequiredStatuses = List.of(UploadDocumentEventStatus.PARSING_ERROR);
        val fptSearchTemplate = QueryUtils.getPatternToLikeCondition(".fpt");
        val fileTypeOrder = when(UPLOAD_DOCUMENT_EVENTS.FILE_NAME.likeIgnoreCase(fptSearchTemplate), 1)
                .otherwise(0);

        return jooq.create()
                .select(UPLOAD_DOCUMENT_EVENTS.ID,
                        UPLOAD_DOCUMENT_EVENTS.FILE_NAME,
                        UPLOAD_DOCUMENT_EVENTS.CONTENT_TYPE,
                        UPLOAD_DOCUMENT_EVENTS.SIZE,
                        UPLOAD_DOCUMENT_EVENTS.DESCRIPTION,
                        UPLOAD_DOCUMENT_EVENTS.DATA_TYPE,
                        UPLOAD_DOCUMENT_EVENTS.STATUS,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_USERNAME,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_TIMESTAMP,
                        UPLOAD_DOCUMENT_EVENTS.PROCESSED_USERNAME,
                        UPLOAD_DOCUMENT_EVENTS.PROCESSED_TIMESTAMP,
                        UPLOAD_DOCUMENT_EVENTS.UPLOAD_DOCUMENT_HEADER_ID,
                        UPLOAD_DOCUMENT_EVENTS.SOURCE,
                        UPLOAD_DOCUMENT_EVENTS.SOURCE_HOST,
                        UPLOAD_DOCUMENT_EVENTS.OCCURRENCE_TIMESTAMP,
                        UPLOAD_DOCUMENT_EVENTS.SUSPENDED)
                .from(UPLOAD_DOCUMENT_EVENTS)
                .where(UPLOAD_DOCUMENT_EVENTS.SOURCE.eq(UploadDocumentEventSource.OUTSIDE_LOAD.name())
                        .and(UPLOAD_DOCUMENT_EVENTS.SUSPENDED.isFalse())
                        .and(UPLOAD_DOCUMENT_EVENTS.DATA_TYPE.in(requiredDataTypes))
                        .and(UPLOAD_DOCUMENT_EVENTS.STATUS.in(requiredStatuses)
                                .or(UPLOAD_DOCUMENT_EVENTS.STATUS.in(fptRequiredStatuses)
                                        .and(UPLOAD_DOCUMENT_EVENTS.FILE_NAME.likeIgnoreCase(fptSearchTemplate)))))
                .orderBy(UPLOAD_DOCUMENT_EVENTS.DATA_TYPE.sortAsc(requiredDataTypes),
                        fileTypeOrder.asc(),
                        UPLOAD_DOCUMENT_EVENTS.OCCURRENCE_TIMESTAMP.asc())
                .fetch(row -> UploadDocumentEventDto.builder()
                        .id(row.get(UPLOAD_DOCUMENT_EVENTS.ID))
                        .fileName(row.get(UPLOAD_DOCUMENT_EVENTS.FILE_NAME))
                        .contentType(row.get(UPLOAD_DOCUMENT_EVENTS.CONTENT_TYPE))
                        .size(row.get(UPLOAD_DOCUMENT_EVENTS.SIZE))
                        .description(row.get(UPLOAD_DOCUMENT_EVENTS.DESCRIPTION))
                        .dataType(row.get(UPLOAD_DOCUMENT_EVENTS.DATA_TYPE, dataTypeConverter))
                        .status(row.get(UPLOAD_DOCUMENT_EVENTS.STATUS, uploadDocumentStatusConverter))
                        .source(row.get(UPLOAD_DOCUMENT_EVENTS.SOURCE, uploadDocumentSourceConverter))
                        .sourceHost(row.get(UPLOAD_DOCUMENT_EVENTS.SOURCE_HOST))
                        .occurrenceTimestamp(row.get(UPLOAD_DOCUMENT_EVENTS.OCCURRENCE_TIMESTAMP))
                        .uploadUsername(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_USERNAME))
                        .uploadTimestamp(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_TIMESTAMP))
                        .processedUsername(row.get(UPLOAD_DOCUMENT_EVENTS.PROCESSED_USERNAME))
                        .processedTimestamp(row.get(UPLOAD_DOCUMENT_EVENTS.PROCESSED_TIMESTAMP))
                        .uploadDocumentHeaderId(row.get(UPLOAD_DOCUMENT_EVENTS.UPLOAD_DOCUMENT_HEADER_ID))
                        .suspended(row.get(UPLOAD_DOCUMENT_EVENTS.SUSPENDED))
                        .build());
    }
}
