package com.icicall.lukoil.superproject.domain.main.transportationorders;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Оказанные услуги по МН для МП/ЗП (ТН).
 */
@Entity
@Table(name = "order_services")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderService {

    private static final int DEFAULT_BATCH_SIZE = 20;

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
     * Период отгрузки.
     */
    @Column(name = "shipping_period", columnDefinition = "date")
    YearMonth shippingPeriod;

    /**
     * Исполнитель на маршруте (справочник КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "service_provider_id", nullable = false)
    @NotNull
    Counterparty serviceProvider;

    /**
     * Тип транспортной услуги.
     */
    @ManyToOne
    @JoinColumn(name = "service_type_id", nullable = false)
    @NotNull
    ServiceType serviceType;

    /**
     * Порядковый номер исполнителя.
     */
    @Column(name = "provider_serial_number", nullable = false)
    int providerSerialNumber;

    /**
     * Порядковый номер услуги (для исполнителя).
     */
    @Column(name = "service_serial_number", nullable = false)
    int serviceSerialNumber;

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
     * Потери на транспортной услуге, т.
     */
    @Column(name = "losses")
    BigDecimal losses;

    /**
     * Норма потерь на транспортной услуге, %.
     */
    @Column(name = "losses_rate")
    BigDecimal lossesRate;

    /**
     * Платежи по сервисным участкам.
     */
    @OneToMany(mappedBy = "orderService", cascade = CascadeType.REMOVE)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<ServicePayment> payments = new ArrayList<>();
}
