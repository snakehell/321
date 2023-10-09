package com.icicall.lukoil.superproject.domain.main.requests;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.IdClass;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "integration_request_responses")
@IdClass(IntegrationRequestResponse.Id.class)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IntegrationRequestResponse {
    /**
     * GUID сообщения.
     */
    @javax.persistence.Id
    @Column(name = "message_id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    @NotNull
    UUID messageId;

    /**
     * Метка времени отправки сообщения.
     */
    @javax.persistence.Id
    @Column(name = "message_timestamp", nullable = false)
    @EqualsAndHashCode.Include
    @NotNull
    Instant messageTimestamp;

    /**
     * Идентификатор системы-отправителя.
     */
    @javax.persistence.Id
    @Column(name = "system_sender", nullable = false)
    @EqualsAndHashCode.Include
    @NotBlank
    String systemSender;

    /**
     * Идентификатор системы-получателя.
     */
    @Column(name = "system_receiver", nullable = false)
    @NotBlank
    String systemReceiver;

    /**
     * Уникальный идентификатор документа.
     */
    @javax.persistence.Id
    @Column(name = "entity_id", nullable = false)
    @EqualsAndHashCode.Include
    @NotBlank
    String entityId;

    /**
     * Статус обработки документа (0 - успешно, иначе - код ошибки).
     */
    @Column(name = "status", nullable = false)
    @NotNull
    Integer status;

    /**
     * Номер документа.
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Cообщения об ошибках обработки в сериализованном виде (JSON).
     */
    @Column(name = "serialized_messages", columnDefinition = "varchar")
    String serializedMessages;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        UUID messageId;
        Instant messageTimestamp;
        String systemSender;
        String entityId;
    }
}
