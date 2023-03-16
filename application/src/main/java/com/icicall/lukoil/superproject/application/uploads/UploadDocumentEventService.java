package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.SearchCriteria;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentEventStatus;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Message;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.ProcessingStatus;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadDocumentEvent;
import com.icicall.lukoil.superproject.parser.FileType;
import com.icicall.lukoil.superproject.parser.Parser;
import com.icicall.lukoil.superproject.parser.Result;
import com.icicall.lukoil.superproject.parser.UploadConfigurationDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.util.StringUtils.getFilenameExtension;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadDocumentEventService {

    UploadDocumentEventsQuery uploadDocumentEventsQuery;
    UploadDocumentEvents uploadDocumentEvents;
    UploadDocumentContents uploadDocumentContents;
    UploadDocumentEventMapper mapper;
    UploadDocumentContentMapper uploadDocumentContentMapper;
    ApplicationEventPublisher publisher;
    ParsersFactory parsersFactory;

    public List<UploadDocumentEventDto> getAll(SearchCriteria searchCriteria) {
        return uploadDocumentEventsQuery.perform(searchCriteria);
    }

    @Transactional
    public <T extends UploadDocumentContentDto> UploadResult upload(
            UploadDocumentEventDto uploadDocumentEventDto,
            Collection<UploadConfigurationDto<T>> uploadConfigurations,
            byte[] content) {
        UploadResult.UploadResultBuilder uploadResultBuilder = UploadResult.builder();

        UploadDocumentEvent entity = mapper.mapToEntity(uploadDocumentEventDto);

        Optional<Parser> parser = Optional.ofNullable(getFilenameExtension(uploadDocumentEventDto.getFileName()))
                .flatMap(FileType::get)
                .flatMap(parsersFactory::findParser);

        if (parser.isPresent()) {
            Result<T> result = parser.get().parse(content, uploadConfigurations);

            val messages = result.getMessages()
                    .stream()
                    .map(this::buildMessage)
                    .collect(Collectors.toList());
            uploadResultBuilder.parsingMessages(messages);

            if (result.hasErrors()) {
                uploadResultBuilder.status(UploadDocumentEventStatus.PARSING_ERROR);
                uploadResultBuilder.parsingMessage(Message.error("Произошла ошибка во время разбора файла"));

                entity.setStatus(UploadDocumentEvent.Status.PARSING_ERROR);
            } else {
                uploadResultBuilder.status(UploadDocumentEventStatus.SUCCESS);
                uploadResultBuilder.parsingMessage(Message.info("Файл загружен успешно"));

                entity.setStatus(UploadDocumentEvent.Status.SUCCESS);
            }
            entity.setProcessedTimestamp(Instant.now());

            UploadDocumentEvent event = uploadDocumentEvents.add(entity);
            event.setDescription(messages.stream()
                    .map(Message::getMessage)
                    .collect(Collectors.joining(", ")));

            result.getResult()
                    .stream()
                    .map(uploadDocumentContentMapper::mapToEntity)
                    .peek(f -> {
                        f.setUploadDocumentEvent(event);
                        ProcessingStatus processingStatus = new ProcessingStatus(ProcessingStatus.Status.PROCESSED,
                                event.getProcessedTimestamp(),
                                null);
                        f.setProcessingStatus(processingStatus);
                    })
                    .forEach(uploadDocumentContents::add);

        } else {
            uploadResultBuilder.status(UploadDocumentEventStatus.PARSING_ERROR);
            uploadResultBuilder.parsingMessage(Message.error("Не найден парсер для этого типа файла"));
            entity.setStatus(UploadDocumentEvent.Status.PARSING_ERROR);
            uploadDocumentEvents.add(entity);
        }

        publisher.publishEvent(buildEvent(uploadDocumentEventDto, content));

        return uploadResultBuilder.build();
    }

    private Message buildMessage(Result.Message message) {
        switch (message.getType()) {
            case INFO:      return Message.info(message.getMessage());
            case WARNING:   return Message.warning(message.getMessage());
            case ERROR:     return Message.error(message.getMessage());
            default:    throw new IllegalArgumentException("Unknown message type: " + message.getType());
        }
    }

    private SaveUploadedFileEvent buildEvent(UploadDocumentEventDto uploadDocumentEventDto, byte[] content) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(uploadDocumentEventDto.getUploadDocumentHeaderId())
                .fileName(uploadDocumentEventDto.getFileName())
                .contentType(uploadDocumentEventDto.getContentType())
                .description(uploadDocumentEventDto.getDescription())
                .state(UploadDocumentState.CREATED)
                .dataType(uploadDocumentEventDto.getDataType())
                .username(uploadDocumentEventDto.getUploadUsername())
                .build();
        UploadDocumentDto uploadDocumentDto = UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(content)
                .build();
        return new SaveUploadedFileEvent(uploadDocumentDto);
    }

    public List<? extends UploadDocumentContentDto> getFileContent(@NotNull UUID uploadDocumentEventId) {
        return uploadDocumentContents.getFileContent(uploadDocumentEventId)
                .stream()
                .map(uploadDocumentContentMapper::mapToDto)
                .collect(Collectors.toList());
    }
}
