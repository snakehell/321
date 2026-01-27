package com.icicall.lukoil.superproject.domain.main.shipments;

import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.enums.SalesMarket;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.utils.TransportEventDatesInfoContent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.icicall.lukoil.superproject.domain.main.shipments.Shipment.DEFAULT_BATCH_SIZE;

/**
 * Отгрузки нефтепродуков НПЗ или продукции НХЗ.
 */
@Entity
@Table(name = "shipments")
@Audited
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@BatchSize(size = DEFAULT_BATCH_SIZE)
public class Shipment implements TransportEventDatesInfoContent {

    static final int DEFAULT_BATCH_SIZE = 5;

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Идентификатор позиции в ИСУ Переработка.
     */
    @Column(name = "code", nullable = false)
    @EqualsAndHashCode.Include
    @NotBlank
    String code;

    /**
     * Рынок сбыта.
     */
    @Column(name = "sales_market")
    @Enumerated(EnumType.STRING)
    SalesMarket salesMarket;

    /**
     * Номер задания на отгрузку в ИСУ Переработка.
     */
    @Column(name = "shipment_order", nullable = false)
    @NotBlank
    String shipmentOrder;

    /**
     * Номер заявки на отгрузки.
     */
    @Column(name = "shipment_request")
    String shipmentRequest;

    /**
     * Код строки заявки на отгрузку в ИСУ Поставки.
     */
    @Column(name = "shipment_request_position")
    String shipmentRequestPosition;

    /**
     * Код строки разнарядки.
     */
    @Column(name = "position_number", nullable = false)
    @NotBlank
    String shipmentOrderPosition;

    /**
     * Дата отгрузки.
     */
    @Column(name = "shipment_date")
    LocalDate shipmentDate;

    /**
     * Номер ГТД (Customs Cargo Declaration).
     */
    @Column(name = "ccd")
    String ccd;

    /**
     * Материал (Справочник КССС "ТМЦ и услуги").
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource materialTechnicalResource;

    /**
     * Вес, тонн.
     */
    @Column(name = "weight")
    BigDecimal weight;

    /**
     * Вес чистый (без примесей), тонн.
     */
    @Column(name = "net_weight")
    BigDecimal netWeight;

    /**
     * Вес с примесями, тонн.
     */
    @Column(name = "weight_with_impurities")
    BigDecimal weightWithImpurities;

    /**
     * Единица измерения весовых полей.
     */
    @Column(name = "weight_uom_code")
    String weightUomCode;

    /**
     * Единица измерения чистого веса netWeight (сконвертированная), КССС.
     */
    @Column(name = "net_weight_uom_code")
    String netWeightUomCode;

    /**
     * При отгрузке фасованной продукции количество в штуках.
     */
    @Column(name = "quantity")
    BigDecimal quantity;

    /**
     * Номер накладной.
     */
    @Column(name = "waybill_number")
    String waybillNumber;

    /**
     * Номер транспортного средства.
     */
    @Column(name = "vehicle_number")
    String vehicleNumber;

    /**
     * Танкер (справочник «Танкеры»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tanker_id")
    Tanker tanker;

    /**
     * Категория движения ТМЦ.
     */
    @Column(name = "move_category")
    String moveCategory;

    /**
     * Код вида отгрузки.
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    ShipmentCondition shipmentCondition;

    /**
     * Станция отправления, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departure_station_id")
    RouteNode departureStation;

    /**
     * Станция назначения, КССС.
     */
    @ManyToOne
    @JoinColumn(name = "destination_station_id")
    RouteNode destinationStation;

    /**
     * Контрагент завода, КССС.
     */
    @ManyToOne
    @JoinColumn(name = "refinery_id", nullable = false)
    @NotNull
    Counterparty refinery;

    /**
     * Грузоотправитель, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipper_id")
    Counterparty shipper;

    /**
     * Получатель, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_id")
    Counterparty consignee;

    /**
     * Экспедитор, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    Counterparty forwarder;

    /**
     * Владелец ресурса, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_owner_id")
    Counterparty resourceOwner;

    /**
     * Статус поставки.
     */
    @Column(name = "confirmed", nullable = false)
    boolean confirmed;

    /**
     * Плательщик, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_id")
    Counterparty payer;

    /**
     * Паспорт качества.
     */
    @Column(name = "certificate_of_quality")
    String certificateOfQuality;

    /**
     * Код позиции квитанции в ИСУ Поставки.
     */
    @Column(name = "ticket_code")
    String ticketCode;

    /**
     * Номер маршрутного поручения в ИСУ Поставки.
     */
    @Column(name = "route_telegram_number")
    String routeTelegramNumber;

    /**
     * Номер разнарядки ИСУ ЛУКОЙЛ.
     */
    @Column(name = "order_number_lukoil")
    String orderNumberLukoil;

    /**
     * Код строки разнарядки (месячной) ИСУ ЛУКОЙЛ / ИСУ ЛЛК.
     */
    @Column(name = "order_position_lukoil")
    String orderPositionLukoil;

    /**
     * Станция пограничного перехода.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "border_crossing_station_id")
    RouteNode borderCrossingStation;

    /**
     * Дата отгрузки.
     */
    @Column(name = "shipping_date")
    LocalDate shippingDate;

    /**
     * Идентификатор системы-отправителя.
     */
    @Column(name = "system_sender")
    String systemSender;

    /**
     * Номер контракта между Заказчиком и грузополучателем.
     */
    @Column(name = "contract_number")
    String contractNumber;

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;

    /**
     * Пункт прибытия.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arrival_point_id")
    RouteNode arrivalPoint;

    /**
     * Дата прибытия.
     */
    @Column(name = "arrival_date")
    LocalDate arrivalDate;

    /**
     * Пункт окончания экспедирования.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarding_termination_point_id")
    RouteNode forwardingTerminationPoint;

    /**
     * Дата окончания экспедирования.
     */
    @Column(name = "forwarding_termination_date")
    LocalDate forwardingTerminationDate;

    /**
     * Дата пересечения границы РФ.
     */
    @Column(name = "border_crossing_date")
    LocalDate borderCrossingDate;

    /**
     * Пункт пересечения границы РФ.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "border_crossing_point_id")
    RouteNode borderCrossingPoint;

    @Override
    public String getActNumber() {
        return waybillNumber;
    }

    @Override
    public LocalDate getActDate() {
        return shipmentDate;
    }

    @Override
    public String getActId() {
        return null;
    }

    @Override
    public String getInitialShipmentId() {
        return id.toString();
    }
}
