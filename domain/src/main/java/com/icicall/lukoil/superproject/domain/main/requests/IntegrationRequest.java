package com.icicall.lukoil.superproject.domain.main.requests;

import com.icicall.lukoil.superproject.domain.main.messages.Message;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Запрос на интеграцию.
 */
@Entity
@Table(name = "integration_requests")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
@ToString
public class IntegrationRequest extends Message {
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Метка времени создания запроса.
     */
    @Column(name = "timestamp", nullable = false)
    @NotNull
    Instant timestamp = Instant.now();

    /**
     * Логин пользователя, создавшего запрос.
     */
    @Column(name = "username")
    String username;

    /**
     * Идентификатор системы-отправителя.
     */
    @Column(name = "system_sender")
    String systemSender;

    /**
     * Идентификатор системы-получателя.
     */
    @Column(name = "system_receiver")
    String systemReceiver;

    /**
     * Поток интеграции.
     */
    @Column(name = "data_flow", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    DataFlow dataFlow;

    /**
     * Тип запроса.
     */
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Type type;

    @OneToMany(cascade = CascadeType.ALL,
            fetch = FetchType.EAGER,
            mappedBy = "integrationRequest",
            orphanRemoval = true)
    List<IntegrationRequestEntity> entities = new ArrayList<>();

    public void setEntities(Collection<IntegrationRequestEntity> entities) {
        this.entities.clear();

        if (entities != null) {
            entities.forEach(e -> e.setIntegrationRequest(this));
            this.entities.addAll(entities);
        }
    }

    @Override
    public UUID getMessageGuid() {
        return id;
    }

    @Override
    public Instant getMessageTimestamp() {
        return timestamp;
    }

    public void setSystemReceivers(String... systemReceivers) {
        setSystemReceiver(String.join(",", systemReceivers));
    }

    public Collection<String> getSystemReceivers() {
        return Arrays.stream(systemReceiver.split(","))
                .collect(Collectors.toList());
    }

    public static IntegrationRequest outcome(@NotNull DataFlow dataFlow) {
        IntegrationRequest integrationRequest = new IntegrationRequest();
        integrationRequest.setDataFlow(dataFlow);
        integrationRequest.setType(Type.OUTCOME);

        return integrationRequest;
    }

    /**
     * Тип запроса.
     */
    public enum Type {
        /**
         * Входящий запрос.
         */
        INCOME,

        /**
         * Исходящий запрос.
         */
        OUTCOME
    }
}
