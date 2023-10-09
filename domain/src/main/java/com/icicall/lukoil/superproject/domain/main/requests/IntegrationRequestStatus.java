package com.icicall.lukoil.superproject.domain.main.requests;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class IntegrationRequestStatus {
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Метка времени.
     */
    @Column(name = "timestamp", nullable = false)
    @NotNull
    Instant timestamp = Instant.now();

    /**
     * Идентификатор запроса.
     */
    @Column(name = "integration_request_id", columnDefinition = "uuid", nullable = false)
    @NotNull
    UUID integrationRequestId;

    /**
     * Идентификатор документа.
     */
    @Column(name = "entity_id", nullable = false)
    @NotNull
    String entityId;

    /**
     * Возвращаемый идентификатор документа.
     */
    @Column(name = "answered_entity_id")
    String answeredEntityId;

    /**
     * Время ответа.
     */
    @Column(name = "answered_timestamp")
    Instant answeredTimestamp;

    /**
     * Номер документа.
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Статус запроса.
     */
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Status status;

    /**
     * Сообщение.
     */
    @Column(name = "message")
    String message;

    public IntegrationRequestStatus(@NotNull IntegrationRequest integrationRequest,
                                    @NotBlank String entityId) {
        this.integrationRequestId = integrationRequest.getId();
        this.entityId = entityId;
    }

    /**
     * Статус запроса.
     */
    public enum Status {
        /**
         * Ожидает обработки/отправки.
         */
        POSTED,
        /**
         * Запрос обработан без передачи.
         */
        SKIPPED_TRANSFER,
        /**
         * Ошибка валидации.
         */
        NOT_VALID_TO_TRANSFER,
        /**
         * Произошла ошибка при передаче.
         */
        FAILED_TRANSFER,
        /**
         * Передан успешно.
         */
        SENT,
        /**
         * Пришел ответ об обработке.
         */
        RESPONSE_RECEIVED,
        /**
         * Пришел ответ о возникшей ошибке при обработке.
         */
        ERROR,
        /**
         * Пришел ответ об успешной обработке.
         */
        SUCCESS,
        /**
         * Статус запроса неизвестен.
         */
        UNKNOWN
    }
}
