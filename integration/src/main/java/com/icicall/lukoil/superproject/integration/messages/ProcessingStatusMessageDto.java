package com.icicall.lukoil.superproject.integration.messages;

import lombok.Value;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;

/**
 * Возвращаемые статусы обработки передаваемых данных.
 */
@Value
public class ProcessingStatusMessageDto {
    /**
     * Идентификатор системы-получателя.
     */
    @NotBlank
    String systemReceiver;

    /**
     * Идентификатор системы-отправителя.
     */
    @NotBlank
    String systemSender;

    /**
     * GUID сообщения.
     */
    @NotBlank
    String messageGuid;

    /**
     * Метка времени отправки сообщения.
     */
    @NotNull
    Instant messageTimestamp;

    @NotNull
    DataFlow dataFlow;

    /**
     * Уникальный идентификатор документа.
     */
    @NotBlank
    String documentId;

    /**
     * Статус обработки документа (0 - успешно, иначе - код ошибки).
     */
    @NotNull
    Integer status;

    /**
     * Номер документа.
     */
    String documentNumber;

    /**
     * Cообщения об ошибках обработки в сериализованном виде (JSON).
     */
    String serializedErrorMessages;

    public enum DataFlow {
        TANKERS,
        ACTS,
        INVENTORY_ACTS,
        ADDITIONAL_ACT_DOCUMENTS
    }
}
