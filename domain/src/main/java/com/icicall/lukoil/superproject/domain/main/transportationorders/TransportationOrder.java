package com.icicall.lukoil.superproject.domain.main.transportationorders;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import com.icicall.lukoil.superproject.domain.main.enums.CompoundType;
import com.icicall.lukoil.superproject.domain.main.enums.Market;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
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
 * Заказ на транспортировку (ТН).
 */
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "transportation_orders")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class TransportationOrder {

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
    @ManyToOne
    @JoinColumn(name = "plan_batch_id", nullable = false)
    @NotNull
    PlanBatch planBatch;

    /**
     * Внешний код.
     */
    @Column(name = "external_code")
    String externalCode;

    /**
     * Дата создания.
     */
    @Column(name = "creation_date", nullable = false)
    @NotNull
    LocalDate creationDate;

    /**
     * Договор с перевозчиком (транспортировка).
     */
    @ManyToOne
    @JoinColumn(name = "transportation_contract_id", nullable = false)
    @NotNull
    Contract transportationContract;

    /**
     * Порядковый номер заказа по контракту.
     */
    @Column(name = "number", nullable = false)
    String number;

    /**
     * Порядковый номер заказа по контракту.
     */
    @Column(name = "serial_number", nullable = false)
    int serialNumber;

    /**
     * Порядковый номер изменения заказа.
     */
    @Column(name = "change_number", nullable = false)
    int changeNumber = 0;

    /**
     * Исходящий номер письма (с началом каждого года заказы создаются с номером 1).
     */
    @Column(name = "outgoing_number")
    Integer outgoingNumber;

    /**
     * Дата исходящего номера заказа.
     */
    @Column(name = "outgoing_number_date")
    LocalDate outgoingNumberDate;

    /**
     * Рынок/Категория поставки.
     */
    @Column(name = "market", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Market market;

    /**
     * Период отгрузки.
     */
    @Column(name = "shipping_period", columnDefinition = "date")
    YearMonth shippingPeriod;

    /**
     * Материал (справочник КССС «Продукты»).
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource material;

    /**
     * Количество, т.
     */
    @Column(name = "quantity", nullable = false)
    @NotNull
    BigDecimal quantity;

    /**
     * Признак расчета потерь с начала маршрута.
     */
    @Column(name = "head_loss_calculated", nullable = false)
    boolean headLossCalculated;

    /**
     * Место отправления (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "departure_point_id")
    RouteNode departurePoint;

    /**
     * Место назначения (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;

    /**
     * Страна назначения (код справочника КССС «Страны»).
     */
    @ManyToOne
    @JoinColumn(name = "destination_country_id")
    Country destinationCountry;

    /**
     * Производитель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "producer_id")
    Counterparty producer;

    /**
     * Грузоотправитель (код справочника КССС «Контрагенты»).
     * Компания, планирующая отгрузку.
     */
    @ManyToOne
    @JoinColumn(name = "consignor_id", nullable = false)
    @NotNull
    Counterparty consignor;

    /**
     * Грузополучатель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "consignee_id")
    Counterparty consignee;

    /**
     * Субгрузополучатель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "sub_consignee_id")
    Counterparty subConsignee;

    /**
     * Плательщик тарифа на транспортировку (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "tariff_payer_id")
    Counterparty tariffPayer;

    /**
     * Экспортер (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "exporter_id")
    Counterparty exporter;

    /**
     * Номер декларации на товары (Customs Cargo Declaration).
     */
    @Column(name = "ccd")
    String ccd;

    /**
     * Получатель по декларации на товары.
     */
    @Column(name = "ccd_recipient")
    String ccdRecipient;

    /**
     * Прочие условия.
     */
    @Column(name = "conditions")
    String conditions;

    /**
     * Примечания.
     */
    @Column(name = "notes")
    String notes;

    /**
     * Ответственный исполнитель.
     */
    @Column(name = "executive")
    String executive;

    /**
     * Номер телефона ответственного исполнителя.
     */
    @Column(name = "executive_phone_number")
    String executivePhoneNumber;

    @Column(name = "order_document_header_id", columnDefinition = "uuid")
    UUID uploadDocumentHeaderId;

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
     * Плановая дата платежа.
     */
    @Column(name = "plan_payment_date")
    LocalDate planPaymentDate;

    /**
     * Тип оплаты (код справочника ТН «Типы оплаты»).
     */
    @ManyToOne
    @JoinColumn(name = "payment_type_id")
    PaymentType paymentType;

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
     * Признак компаундирования.
     */
    @Column(name = "compounding")
    Boolean compounding;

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
     * Маршрут (справочник ТН «Маршруты»).
     */
    @ManyToOne
    @JoinColumn(name = "route_id")
    Route route;

    /**
     * Номер позиции в порту.
     */
    @Column(name = "port_position_number")
    String portPositionNumber;

    /**
     * Дата начала отгрузки.
     */
    @Column(name = "shipping_date_since")
    LocalDate shippingDateSince;

    /**
     * Дата окончания отгрузки.
     */
    @Column(name = "shipping_date_till")
    LocalDate shippingDateTill;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted = false;

    /**
     * Раскладка по сервисным участкам, плановый объем.
     */
    @OneToMany(mappedBy = "transportationOrder")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<OrderService> services = new ArrayList<>();

    @Column(name = "transportation_order_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    TransportationOrderType transportationOrderType;

    /**
     * Вид компаундирования.
     */
    @Column(name = "compound_type")
    @Enumerated(EnumType.STRING)
    CompoundType compoundType;

    /**
     * Внешний код S/4HANA для МП.
     */
    @Column(name = "route_telegram_external_code")
    @EqualsAndHashCode.Include
    @ToString.Include
    String routeTelegramExternalCode;

    /**
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_place_id")
    SalesPlace salesPlace;

    /**
     * Владелец графика.
     */
    @Column(name = "schedule_owner_name")
    String scheduleOwnerName;

    /**
     * Тексты и реквизиты документов.
     */
    @OneToMany(mappedBy = "transportationOrder")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<Document> documents = new ArrayList<>();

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
     * Список внешних кодов документов для заказа.
     */
    @OneToMany(mappedBy = "transportationOrder")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<TransportationOrderCode> codes = new HashSet<>();

    /**
     * Объем при закрытии, т.
     */
    @Column(name = "closure_quantity")
    BigDecimal closureQuantity;

    /**
     * Номер месячной заявки.
     */
    @Column(name = "monthly_request_number")
    String monthlyRequestNumber;
}
