package com.icicall.lukoil.superproject.domain.main.messages;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbound_messages")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
@ToString
public class OutboundMessage extends Message {
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    final UUID id = UUID.randomUUID();

    /**
     * Метка времени отправки сообщения.
     */
    @Column(name = "timestamp", nullable = false)
    @NotNull
    Instant timestamp;

    /**
     * Идентификатор системы-отправителя.
     */
    @Column(name = "system_sender", nullable = false)
    @NotBlank
    String systemSender;

    /**
     * Идентификатор системы-получателя.
     */
    @Column(name = "system_receiver", nullable = false)
    @NotBlank
    String systemReceiver;

    @Column(name = "data_flow", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    DataFlow dataFlow;

    @Override
    public UUID getMessageGuid() {
        return id;
    }

    @Override
    public Instant getMessageTimestamp() {
        return timestamp;
    }

    public OutboundMessage(DataFlow dataFlow, String systemSender) {
        this.systemSender = systemSender;
        this.dataFlow = dataFlow;
        timestamp = Instant.now();
    }

    public enum DataFlow {
        TANKERS,
        ACTS,
        INVENTORY_ACTS,
        ADDITIONAL_ACT_DOCUMENTS
    }
}
