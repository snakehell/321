package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.Approval;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.TransshipmentActCreator;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import com.icicall.lukoil.superproject.domain.main.tankers.Tanker;
import com.icicall.lukoil.superproject.domain.main.utils.ArrivalInfoContent;
import com.icicall.lukoil.superproject.domain.main.utils.TransportEventDatesInfoContent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct.DEFAULT_BATCH_SIZE;

/**
 * Акты слива, отгрузки и перевалки.
 */
@Entity
@Table(name = "transshipment_acts")
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@BatchSize(size = DEFAULT_BATCH_SIZE)
public class TransshipmentAct implements ArrivalInfoContent, TransportEventDatesInfoContent {

    static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * Уникальный идентификатор документа.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Источник создания.
     */
    @Column(name = "creator", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    TransshipmentActCreator creator = TransshipmentActCreator.USER;

    /**
     * Номер документа текущей операции.
     */
    @Column(name = "number", nullable = false)
    @NotBlank
    String number;

    /**
     * Дата документа текущей операции.
     */
    @Column(name = "date", nullable = false)
    @NotNull
    LocalDate date;

    /**
     * Дата поставки текущей операции.
     */
    @Column(name = "delivery_date")
    LocalDate deliveryDate;

    /**
     * Дата прибытия.
     */
    @Column(name = "arrival_date")
    LocalDate arrivalDate;

    /**
     * Дата окончания экспедирования.
     */
    @Column(name = "forwarding_termination_date")
    LocalDate forwardingTerminationDate;

    /**
     * Тип документа.
     */
    @ManyToOne
    @JoinColumn(name = "transshipment_act_type_id", nullable = false)
    @NotNull
    TransshipmentActType actType;

    /**
     * Тип операции.
     * RECEIPT (прием, код в WS S4HANA - 1)
     * DISPATCH (отгрузка, код в WS S4HANA - 2)
     */
    @Column(name = "operation", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Operation operation;

    /**
     * Тип груза.
     * OIL (Нефть)
     * GAS_CONDENSATE (Газовый конденсат)
     * OIL_PRODUCT (Нефтепродукт)
     */
    @Column(name = "cargo_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    CargoType cargoType;

    /**
     * Материал (справочник КССС «Продукты»).
     */
    @ManyToOne
    @JoinColumn(name = "material_id", nullable = false)
    @NotNull
    MaterialTechnicalResource material;

    /**
     * Условие отгрузки (справочника КССС «Условия отгрузки»).
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id", nullable = false)
    @NotNull
    ShipmentCondition shipmentCondition;

    /**
     * Пункт перевалки (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "transshipment_point_id", nullable = false)
    @NotNull
    RouteNode transshipmentPoint;

    /**
     * Пункт назначения (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "destination_point_id")
    RouteNode destinationPoint;

    /**
     * Пункт прибытия (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "arrival_point_id")
    RouteNode arrivalPoint;

    /**
     * Пункт окончания экспедирования (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "forwarding_termination_point_id")
    RouteNode forwardingTerminationPoint;

    /**
     * Танкер (справочник «Танкеры»).
     */
    @ManyToOne
    @JoinColumn(name = "tanker_id")
    Tanker tanker;

    /**
     * Номер транспортного средства (в случае трубной отгрузки 'PIPE').
     */
    @Column(name = "vehicle_number")
    String vehicleNumber;

    /**
     * Масса нетто по документу, т.
     */
    @Column(name = "document_value")
    BigDecimal documentValue;

    /**
     * Время последнего изменения задачи (время последнего сохранения в БД).
     */
    @Version
    @Column(name = "last_change_timestamp", nullable = false)
    @EqualsAndHashCode.Include
    Instant lastChangeTimestamp;

    /**
     * Объем по акту в единицах измерения.
     */
    @Embedded
    Amount amount;

    /**
     * Объемы по акту в доп. единицах измерения.
     */
    @ElementCollection
    @CollectionTable(name = "transshipment_act_amounts",
            joinColumns = @JoinColumn(name = "transshipment_act_id"))
    @Fetch(value = FetchMode.SUBSELECT)
    Set<Amount> additionalAmounts = new HashSet<>();

    /**
     * Сбытовой заказ.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id")
    Contract salesOrder;

    /**
     * Позиция сбытового заказа.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_position_id")
    ContractPosition salesOrderPosition;

    /**
     * Позиции акта.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "transshipmentAct", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<TransshipmentActPosition> positions = new HashSet<>();

    /**
     * Параметры объемно-массового пересчета (паспорт качества).
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "transshipmentAct", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<VolumeWeightRecalculationParam> volumeWeightRecalculationParams = new HashSet<>();

    /**
     * Дополнительные документы к акту.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "transshipmentAct", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<AdditionalDocument> additionalDocuments = new HashSet<>();

    /**
     * Статус согласования акта.
     */
    @Embedded
    Approval approval;

    /**
     * Версия сущности в разрезе доп.документов для целей интеграции.
     */
    @Column(name = "additional_documents_version")
    Instant additionalDocumentsVersion;

    /**
     * Признак создания акта перевалки с типом действия "Отгрузка" на основе документа первичной отгрузки.
     */
    @Column(name = "transshipment_from_shipment", nullable = false)
    boolean transshipmentFromShipment = false;

    /**
     * Позиция сбытового/агентского контракта.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_contract_position_id")
    ContractPosition salesContractPosition;

    /**
     * Условие поставки позиции сбытового/агентского контракта.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_contract_supply_condition_id")
    SupplyCondition salesContractSupplyCondition;

    /**
     * Направление поставки позиции сбытового/агентского контракта.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_contract_supply_direction_id")
    SupplyDirection salesContractSupplyDirection;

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

    public void setPositions(Collection<TransshipmentActPosition> positions) {
        this.positions.clear();

        if (positions != null) {
            positions.forEach(p -> p.setTransshipmentAct(this));
            this.positions.addAll(positions);
        }
    }

    public void setVolumeWeightRecalculationParams(
            Collection<VolumeWeightRecalculationParam> volumeWeightRecalculationParams) {
        this.volumeWeightRecalculationParams.clear();

        if (volumeWeightRecalculationParams != null) {
            volumeWeightRecalculationParams.forEach(p -> p.setTransshipmentAct(this));
            this.volumeWeightRecalculationParams.addAll(volumeWeightRecalculationParams);
        }
    }

    public void setAdditionalDocuments(Collection<AdditionalDocument> additionalDocuments) {
        this.additionalDocuments.clear();

        if (additionalDocuments != null) {
            additionalDocuments.forEach(p -> p.setTransshipmentAct(this));
            this.additionalDocuments.addAll(additionalDocuments);
        }
    }

    @Override
    public String getActNumber() {
        return number;
    }

    @Override
    public LocalDate getActDate() {
        return date;
    }

    @Override
    public String getActId() {
        return id.toString();
    }

    @Override
    public String getInitialShipmentId() {
        return null;
    }

    @Override
    public String getCode() {
        return null;
    }

    @Override
    public String getTicketCode() {
        return null;
    }
}
