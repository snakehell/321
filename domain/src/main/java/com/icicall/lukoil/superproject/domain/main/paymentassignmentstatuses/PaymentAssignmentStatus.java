package com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses;

import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Данные по оплате ЗП.
 */
@Entity
@Table(name = "payment_assignment_statuses")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PaymentAssignmentStatus {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Статус оплаты.
     */
    @Column(name = "payment_order_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    PaymentOrderStatus paymentOrderStatus;

    /**
     * Комплект документов на транспортировку с данными по ЗП.
     */
    @OneToOne
    @JoinColumn(name = "shipping_document_id", nullable = false)
    @NotNull
    ShippingDocument shippingDocument;
}
