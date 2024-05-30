package com.icicall.lukoil.superproject.domain.main.requests;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "integration_request_bodies")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class IntegrationRequestBody {
    /**
     * ID сообщения.
     */
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Идентификатор запроса.
     */
    @Column(name = "integration_request_id", columnDefinition = "uuid", nullable = false)
    @NotNull
    UUID integrationRequestId;

    /**
     * Метка времени создания запроса.
     */
    @Column(name = "timestamp", nullable = false)
    @NotNull
    Instant timestamp = Instant.now();

    /**
     * Идентификатор сущности.
     */
    @Column(name = "entity_id")
    String entityId;

    /**
     * Версия сущности для целей интеграции.
     */
    @Column(name = "entity_integration_version")
    Instant entityIntegrationVersion;

    /**
     * Содержимое сообщения в сериализованном виде (JSON).
     */
    @Column(name = "serialized_body", columnDefinition = "varchar")
    String serializedBody;
}
