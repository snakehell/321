package com.icicall.lukoil.superproject.integration.utils;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.integration.common.DocumentStatus;
import com.icicall.lukoil.superproject.integration.common.Identifiable;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;

@UtilityClass
public class StatusUtils {

    public <D, E> DocumentStatus buildDocumentStatus(D dto,
                                                     Status<E> status,
                                                     Function<D, String> docIdExtractor,
                                                     Function<D, String> numberExtractor) {
        return DocumentStatus.builder()
                .documentId(docIdExtractor.apply(dto))
                .status(status.hasErrors() ? 1 : 0)
                .number(numberExtractor.apply(dto))
                .messages(buildMessages(status))
                .build();
    }

    public <D extends Identifiable, E> DocumentStatus buildDocumentStatus(D dto,
                                                                          Status<E> status,
                                                                          Function<Status<E>, String> numberExtractor) {
        return DocumentStatus.builder()
                .documentId(dto.getId())
                .status(status.hasErrors() ? 1 : 0)
                .number(numberExtractor.apply(status))
                .messages(buildMessages(status))
                .build();
    }

    private <E> Collection<DocumentStatus.Message> buildMessages(Status<E> status) {
        return status.getMessages()
                .stream()
                .filter(m -> m.getType() != Status.Message.Type.INFO)
                .map(m -> new DocumentStatus.Message(
                        String.valueOf(m.getIndex()),
                        convertMessageType(m.getType()),
                        buildMessage(m, false)))
                .collect(Collectors.collectingAndThen(toList(),
                        messages -> messages.isEmpty()
                                ? null
                                : messages));
    }

    private String convertMessageType(Status.Message.Type type) {
        return type.name().substring(0, 1);
    }

    private String buildMessage(Status.Message message, boolean withType) {
        return (withType
                ? message.getType().name() + ": "
                : "")
                + (StringUtils.hasText(message.getObjectCode())
                ? "object=" + message.getObjectCode() + ", "
                : "")
                + (StringUtils.hasText(message.getMarker())
                ? "field=" + message.getMarker() + ", "
                : "")
                + message.getMessage();
    }

    public void addImportSkippedMessage(Status.Builder status) {
        status.addValidationError((String) null, getImportSkippedMessage());
    }

    private String getImportSkippedMessage() {
        return "SKIPPED IMPORT";
    }

    private boolean isSkippedMessage(Status.Message message) {
        return message.getType() == Status.Message.Type.ERROR
                && getImportSkippedMessage().equalsIgnoreCase(message.getMessage());
    }

    public boolean isImportSkipped(Status<?> status) {
        return status.getMessages()
                .stream()
                .anyMatch(StatusUtils::isSkippedMessage);
    }

    public String buildImportSkippedMessage(Status<?> status) {
        return status.getMessages()
                .stream()
                .filter(m -> !isSkippedMessage(m))
                .map(m -> buildMessage(m, true))
                .collect(joining("\n"));
    }

    public String buildImportStatusMessage(Status<?> status) {
        return status.getMessages()
                .stream()
                .filter(m -> m.getType() != Status.Message.Type.INFO)
                .map(m -> buildMessage(m, true))
                .collect(collectingAndThen(joining("\n"),
                        msg -> msg.isBlank()
                                ? null
                                : msg));
    }
}
