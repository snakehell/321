package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import com.icicall.lukoil.superproject.integration.monitoring.MonitoringItem;
import lombok.Value;
import lombok.experimental.FieldNameConstants;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Заголовок данных о последующих документах.
 */
@Value
@FieldNameConstants
public class ExternalLinkedDocumentsHeaderDto implements MonitoringItem {
    /**
     * GUID сообщения.
     */
    @NotBlank(message = "GUID сообщения не указан")
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    @NotNull(message = "Метка времени отправки сообщения не указана")
    Instant messageTimestamp;

    /**
     * GUID сообщения запроса.
     */
    String messageRequestGuid;

    /**
     * Метка времени отправки сообщения запроса.
     */
    Instant messageRequestTimestamp;

    /**
     * ID документа (СУПер-Т), для которого передается поток.
     */
    @NotNull(message = "ID документа, для которого передается поток, не указан")
    UUID documentIdPrev;

    /**
     * Тип документа, для которого передается поток.
     */
    @NotBlank(message = "Тип документа, для которого передается поток, не указан")
    String documentTypePrev;

    /**
     * Система получатель.
     */
    @NotBlank(message = "Идентификатор системы-получателя не указан")
    String systemReceiver;

    /**
     * Система отправитель.
     */
    @NotBlank(message = "Идентификатор системы-отправителя не указан")
    String systemSender;

    /**
     * Массив последующих документов.
     */
    @Valid
    List<ExternalLinkedDocumentDto> externalLinkedDocuments = new ArrayList<>();
}
