package com.icicall.lukoil.superproject.domain.main.requests;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "integration_request_statuses")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IntegrationRequestStatus {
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

    public static IntegrationRequestStatus of(IntegrationRequest integrationRequest) {
        IntegrationRequestStatus integrationRequestStatus = new IntegrationRequestStatus();
        integrationRequestStatus.setIntegrationRequestId(integrationRequest.getId());
        return integrationRequestStatus;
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
         * Произошла ошибка при передаче.
         */
        FAILED_TRANSFER,
        /**
         * Передан успешно.
         */
        SENT,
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
