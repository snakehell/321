package com.icicall.lukoil.superproject.domain.main.transportationorders;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Коды для заказов на транспортировку (ТН).
 */
@Entity
@Table(name = "transportation_order_codes")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransportationOrderCode {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Заказ на транспортировку (ТН).
     */
    @ManyToOne
    @JoinColumn(name = "transportation_order_id", nullable = false)
    @NotNull
    TransportationOrder transportationOrder;

    /**
     * Тип кода.
     */
    @Column(name = "code_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    EntityCodeType codeType;

    /**
     * Атрибут/доп.идентификатор.
     */
    @Column(name = "property")
    String property;

    /**
     * Значение кода.
     */
    @Column(name = "value", nullable = false)
    @NotBlank
    String value;

    public enum EntityCodeType {
        PAYMENT_ASSIGNMENT
    }
}
