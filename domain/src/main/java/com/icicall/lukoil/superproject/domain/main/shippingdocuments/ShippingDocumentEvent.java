package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.requests.DataFlow;
import com.icicall.lukoil.superproject.domain.main.uploads.DataType;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

/**
 * События по документам транспортного заказа (ТН).
 */
@Entity
@Table(name = "shipping_document_events")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
public class ShippingDocumentEvent {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Внешний код.
     */
    @Column(name = "shipping_document_external_code", nullable = false)
    @NotBlank
    String externalCode;

    /**
     * Порядковый номер заказа по контракту.
     */
    @Column(name = "shipping_document_order_number")
    String orderNumber;

    /**
     * Тип данных.
     */
    @Column(name = "data_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    DataType dataType;

    /**
     * Поток интеграции.
     */
    @Column(name = "data_flow")
    @Enumerated(EnumType.STRING)
    DataFlow dataFlow;

    /**
     * Статус загрузки/обработки.
     */
    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    EventType type;

    /**
     * Статус загрузки/обработки.
     */
    @Column(name = "event_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    EventStatus status;

    /**
     * Дата/время создания события.
     */
    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;

    /**
     * Дата и время последнего изменения записи.
     */
    @Column(name = "modified_timestamp")
    @LastModifiedDate
    Instant modifiedTimestamp;

    public enum EventType {
        NOTIFICATION,
        INTEGRATION_REQUEST
    }

    public enum EventStatus {
        ACTIVE,
        DISABLED
    }
}
