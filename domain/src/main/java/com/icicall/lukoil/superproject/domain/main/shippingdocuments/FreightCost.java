package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Фрахтовые расходы.
 */
@Entity
@Table(name = "freight_costs")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FreightCost {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Плановая партия.
     */
    @OneToOne
    @JoinColumn(name = "plan_batch_id")
    PlanBatch planBatch;

    /**
     * Заказ на транспортировку (ТН).
     */
    @ManyToOne
    @JoinColumn(name = "shipping_document_id", nullable = false)
    @NotNull
    ShippingDocument shippingDocument;

    /**
     * Связанная позиция платежа по сервисным участкам.
     */
    @ManyToOne
    @JoinColumn(name = "service_payment_id")
    ServicePayment servicePayment;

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
     * Сумма по тарифу для УМН (без НДС).
     */
    @Column(name = "payment_sum")
    BigDecimal paymentSum;

    /**
     * Из них налог.
     * Сумма НДС для УМН.
     */
    @Column(name = "tax_sum")
    BigDecimal taxSum;

    /**
     * Ставка налога, %.
     */
    @Column(name = "tax_rate")
    BigDecimal taxRate;

    /**
     * Значение тарифа.
     * Тариф на тонну/км для УМН.
     */
    @Column(name = "tariff")
    BigDecimal tariff;

    /**
     * Признак расчета потерь с начала маршрута.
     * true – расчет с начала маршрута, false – расчет с конца маршрута.
     */
    @Column(name = "head_loss_calculated", nullable = false)
    boolean headLossCalculated;

    /**
     * Внешний код S/4HANA.
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;

    /**
     * Метка времени изменения сущности для целей интеграции.
     */
    @Column(name = "integration_version")
    Instant integrationVersion;
}
