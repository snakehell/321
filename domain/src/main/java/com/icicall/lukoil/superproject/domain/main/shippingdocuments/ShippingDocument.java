package com.icicall.lukoil.superproject.domain.main.shippingdocuments;

import com.icicall.lukoil.superproject.domain.main.paymentassignmentstatuses.PaymentAssignmentStatus;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Комплект документов на транспортировку.
 */
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "shipping_documents")
@NoArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class ShippingDocument {
    private static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @ToString.Include
    UUID id = UUID.randomUUID();

    /**
     * Плановая партия.
     */
    @OneToOne
    @JoinColumn(name = "plan_batch_id", nullable = false)
    @NotNull
    PlanBatch planBatch;

    /**
     * Внешний код.
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Порядковый номер заказа по контракту.
     */
    @Column(name = "order_number")
    String orderNumber;

    /**
     * Дата заказа.
     */
    @Column(name = "order_date")
    LocalDate orderDate;

    /**
     * Статус (код справочника ТН «Статусы»).
     */
    @ManyToOne
    @JoinColumn(name = "status_id")
    Status status;

    /**
     * Номер ЗП.
     */
    @Column(name = "payment_assignment_number")
    String paymentAssignmentNumber;

    /**
     * Дата ЗП.
     */
    @Column(name = "payment_assignment_date")
    LocalDate paymentAssignmentDate;

    /**
     * Номер МП.
     */
    @Column(name = "route_telegram_number")
    String routeTelegramNumber;

    /**
     * Дата МП.
     */
    @Column(name = "route_telegram_date")
    LocalDate routeTelegramDate;

    /**
     * Количество, т.
     */
    @Column(name = "quantity")
    BigDecimal quantity;

    /**
     * Признак расчета потерь с начала маршрута.
     */
    @Column(name = "head_loss_calculated")
    Boolean headLossCalculated;

    /**
     * Маршрут (справочник ТН «Маршруты»).
     */
    @ManyToOne
    @JoinColumn(name = "route_id")
    Route route;

    /**
     * Тип оплаты (код справочника ТН «Типы оплаты»).
     */
    @ManyToOne
    @JoinColumn(name = "payment_type_id")
    PaymentType paymentType;

    /**
     * Плановая дата платежа.
     */
    @Column(name = "plan_payment_date")
    LocalDate planPaymentDate;

    /**
     * Период отгрузки (по данным ТН).
     */
    @Column(name = "shipping_period", columnDefinition = "date")
    YearMonth shippingPeriod;

    /**
     * Лицензия.
     */
    @Column(name = "licence")
    String licence;

    /**
     * Декларация.
     */
    @Column(name = "declaration")
    String declaration;

    /**
     * Внешний код S/4HANA для МП.
     */
    @Column(name = "route_telegram_external_code")
    @EqualsAndHashCode.Include
    @ToString.Include
    String routeTelegramExternalCode;

    /**
     * Масса по сверке МП.
     */
    @Column(name = "reconciliation_route_telegram_mass")
    BigDecimal reconciliationRouteTelegramMass;

    /**
     * Масса по сверке факта.
     */
    @Column(name = "reconciliation_actual_mass")
    BigDecimal reconciliationActualMass;

    /**
     * Дата отчета по сверке.
     */
    @Column(name = "reconciliation_report_date")
    LocalDate reconciliationReportDate;

    /**
     * Объем при закрытии, т.
     */
    @Deprecated
    @Column(name = "closure_quantity")
    BigDecimal closureQuantity;

    /**
     * Место отправления (справочник КССС «Транспортные узлы»).
     * Используется для кастомизации передачи данных.
     */
    @ManyToOne
    @JoinColumn(name = "departure_point_id")
    RouteNode departurePoint;

    /**
     * Место назначения (справочник КССС «Транспортные узлы»).
     * Используется для кастомизации передачи данных.
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;

    /**
     * Раскладка по сервисным участкам, плановый объем.
     */
    @OneToMany(mappedBy = "shippingDocument")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<OrderService> services = new ArrayList<>();

    /**
     * Тексты и реквизиты документов.
     */
    @OneToMany(mappedBy = "shippingDocument")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<DocumentText> texts = new ArrayList<>();

    /**
     * Список внешних кодов документов для заказа.
     */
    @OneToMany(mappedBy = "shippingDocument")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<ShippingDocumentCode> codes = new HashSet<>();

    /**
     * Данные по оплате ЗП.
     */
    @OneToOne(mappedBy = "shippingDocument")
    PaymentAssignmentStatus paymentAssignmentStatus;

    public ShippingDocument(PlanBatch planBatch) {
        this.planBatch = planBatch;
    }
}
