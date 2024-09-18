package com.icicall.lukoil.superproject.application.uploads.transshipmentacts;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEventMapper;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentEvents;
import com.icicall.lukoil.superproject.application.uploads.UploadDocumentStages;
import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadStatus;
import com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessingResult;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.TransshipmentActUploadEventDto;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.UploadDocumentEventHistory;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.UploadDocumentEventHistory.UploadDocumentEventHistoryBuilder;
import com.icicall.lukoil.superproject.domain.main.uploads.stages.UploadDocumentStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.PARSING;
import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.PROCESSING;
import static com.icicall.lukoil.superproject.common.uploads.stages.UploadDocumentStageType.SAVING;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActUploadService {
    UploadDocumentEvents uploadDocumentEvents;
    UploadDocumentStages uploadDocumentStages;
    TransshipmentActUploadEventsQuery transshipmentActUploadEventsQuery;
    UploadDocumentEventMapper uploadDocumentEventMapper;
    UploadStatusMapper uploadStatusMapper;
    ObjectMapper objectMapper;

    public List<TransshipmentActUploadEventDto> getAll(SearchCriteria searchCriteria) {
        return transshipmentActUploadEventsQuery.perform(searchCriteria);
    }

    public Optional<UploadDocumentEventHistory> findHistory(@NotNull UUID uploadDocumentEventId)
            throws JsonProcessingException {
        Optional<UploadDocumentEventDto> found = Optional.ofNullable(uploadDocumentEvents.get(uploadDocumentEventId))
                .map(uploadDocumentEventMapper::mapToDto);

        if (found.isEmpty()) {
            return Optional.empty();
        }

        UploadDocumentEventHistoryBuilder historyBuilder = UploadDocumentEventHistory.builder()
                .event(found.get());

        addStageData(uploadDocumentEventId,
                PARSING,
                historyBuilder::parsingStatus,
                new TypeReference<>(){},
                historyBuilder::parsingMessages);

        addStageData(uploadDocumentEventId,
                PROCESSING,
                historyBuilder::processingStatus,
                new TypeReference<ProcessingResult>(){},
                processingResult -> addProcessingResult(historyBuilder, processingResult));

        addStageData(uploadDocumentEventId, SAVING, historyBuilder::savingStatus, null, null);

        return Optional.of(historyBuilder.build());
    }

    private void addProcessingResult(UploadDocumentEventHistoryBuilder historyBuilder,
                                     ProcessingResult processingResult) {
        if (processingResult != null) {
            historyBuilder.receipts(processingResult.getReceipts());
            historyBuilder.dispatches(processingResult.getDispatches());
        }
    }

    private <T> void addStageData(@NotNull UUID uploadDocumentEventId,
                                  @NotNull UploadDocumentStageType stageType,
                                  @NotNull Consumer<UploadStatus> statusConsumer,
                                  TypeReference<T> detailsTypeReference,
                                  Consumer<T> detailsConsumer) throws JsonProcessingException {
        Optional<UploadDocumentStage> foundStage = uploadDocumentStages.find(uploadDocumentEventId, stageType);

        if (foundStage.isPresent()) {
            UploadDocumentStage stage = foundStage.get();

            statusConsumer.accept(uploadStatusMapper.mapToUploadStatus(stage.getStatus()));

            if (detailsConsumer != null && StringUtils.hasText(stage.getSerializedDetails())) {
                T details = objectMapper.readerFor(detailsTypeReference)
                        .readValue(stage.getSerializedDetails());

                detailsConsumer.accept(details);
            }
        }
    }
}
