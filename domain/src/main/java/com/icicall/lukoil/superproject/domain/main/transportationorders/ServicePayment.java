package com.icicall.lukoil.superproject.domain.main.transportationorders;

import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.enums.Unit;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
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
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Платежи по сервисным участкам, плановая тарифная выручка (ТН).
 */
@Entity
@Table(name = "service_payments")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ServicePayment {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Услуга на сервисном участке (ТН).
     */
    @ManyToOne
    @JoinColumn(name = "order_service_id", nullable = false)
    @NotNull
    OrderService orderService;

    /**
     * Исходный код услуги (ТН).
     */
    @Column(name = "source_service_code")
    String sourceServiceCode;

    /**
     * Услуга (справочник КССС «ТМЦ и услуги»).
     */
    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    @NotNull
    MaterialTechnicalResource service;

    /**
     * Объем на приеме, т.
     */
    @Column(name = "quantity_in", nullable = false)
    @NotNull
    BigDecimal quantityIn;

    /**
     * Объем на сдаче, т.
     */
    @Column(name = "quantity_out", nullable = false)
    @NotNull
    BigDecimal quantityOut;

    /**
     * Валюта (справочник КССС «Валюты»).
     */
    @ManyToOne
    @JoinColumn(name = "currency_id", nullable = false)
    @NotNull
    Currency currency;

    /**
     * Платеж по финансовой услуге.
     */
    @Column(name = "payment_sum")
    BigDecimal paymentSum;

    /**
     * Из них налог.
     */
    @Column(name = "tax_sum")
    BigDecimal taxSum;

    /**
     * Ставка налога, %.
     */
    @Column(name = "tax_rate")
    BigDecimal taxRate;

    /**
     * Платеж + налог.
     */
    @Column(name = "total_sum")
    BigDecimal totalSum;

    /**
     * Значение тарифа.
     */
    @Column(name = "tariff_rate")
    BigDecimal tariffRate;

    /**
     * Единица тарификации.
     */
    @Column(name = "unit")
    @Enumerated(EnumType.STRING)
    Unit unit;

    /**
     * Дата начала действия тарифа.
     */
    @Column(name = "tariff_start_date")
    LocalDate startDate;

    /**
     * Длина участка транспортной услуги.
     */
    @Column(name = "service_length")
    BigDecimal serviceLength;

    /**
     * Признак расчета потерь с начала маршрута.
     * true – расчет с начала маршрута, false – расчет с конца маршрута.
     */
    @Column(name = "head_loss_calculated", nullable = false)
    boolean headLossCalculated;

    /**
     * ID типа документа.
     */
    @Column(name = "document_type_id")
    Integer documentTypeId;

    /**
     * Порядковый номер ЗП.
     */
    @Column(name = "payment_assignment_order_number")
    Integer paymentAssignmentOrderNumber;

    /**
     * Связанная позиция платежа по сервисным участкам.
     * Агентская услуга ссылается на позицию, из которой она сформирована.
     */
    @ManyToOne
    @JoinColumn(name = "related_service_payment_id")
    ServicePayment relatedServicePayment;

    /**
     * Внешний код S/4HANA.
     */
    @Column(name = "external_code")
    @ToString.Include
    String externalCode;

    /**
     * Признак удаления платежа.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;
}
