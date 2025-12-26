package com.icicall.lukoil.superproject.domain.main.planbatches;

import com.icicall.lukoil.superproject.domain.main.Amount;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import com.icicall.lukoil.superproject.domain.main.cargoflows.CargoFlow;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.CompoundType;
import com.icicall.lukoil.superproject.domain.main.enums.Market;
import com.icicall.lukoil.superproject.domain.main.enums.ReadinessStatus;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.supplyconditions.SupplyCondition;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.AttributeOverride;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch.DEFAULT_BATCH_SIZE;

/**
 * Плановые партии.
 */
@Entity
@Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
@Table(name = "plan_batches")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
@EntityListeners(AuditingEntityListener.class)
@BatchSize(size = DEFAULT_BATCH_SIZE)
public class PlanBatch {

    static final int DEFAULT_BATCH_SIZE = 5;

    /**
     * ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    @EqualsAndHashCode.Include
    @ToString.Include
    Integer id;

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
     * Дата создания записи в БД.
     */
    @Column(name = "created_timestamp", updatable = false)
    @CreatedDate
    Instant createdTimestamp;

    /**
     * Хоз. операция.
     */
    @ManyToOne
    @JoinColumn(name = "business_operation_id", nullable = false)
    @NotNull
    BusinessOperation businessOperation;

    /**
     * Рынок.
     */
    //TODO: Define default value by rules (?) or drop
    @Column(name = "market", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    Market market = Market.INTERNAL;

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
     * Код сорта нефти.
     */
    @ManyToOne
    @JoinColumn(name = "oil_type_id")
    OilType oilType;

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
    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "quantity_net"))
    Amount amount;

    /**
     * Признак расчета потерь с начала маршрута.
     * true – расчет с начала маршрута, false – расчет с конца маршрута.
     */
    @Column(name = "head_loss_calculated", nullable = false)
    boolean headLossCalculated;

    /**
     * Период отгрузки.
     */
    @Column(name = "shipping_period", columnDefinition = "date", nullable = false)
    @NotNull
    YearMonth shippingPeriod;

    /**
     * Договор продажи.
     */
    @ManyToOne
    @JoinColumn(name = "sales_contract_id")
    Contract salesContract;

    /**
     * Позиция договора продажи.
     */
    @ManyToOne
    @JoinColumn(name = "sales_contract_position_id")
    ContractPosition salesContractPosition;

    /**
     * Заказ.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_id")
    Contract salesOrder;

    /**
     * Позиция заказа.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_order_position_id")
    ContractPosition salesOrderPosition;

    /**
     * Договор закупки.
     */
    @ManyToOne
    @JoinColumn(name = "purchase_contract_id")
    Contract purchaseContract;

    /**
     * Позиция договора закупки.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_position_id")
    ContractPosition purchaseContractPosition;

    /**
     * Условие поставки (справочник КССС «Условия поставки»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supply_condition_id")
    SupplyCondition supplyCondition;

    /**
     * Направление поставки (справочник КССС «Направления поставки»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supply_direction_id")
    SupplyDirection supplyDirection;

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
     * Грузоотправитель (код справочника КССС «Контрагенты»).
     * Компания, планирующая отгрузку.
     */
    @ManyToOne
    @JoinColumn(name = "consignor_id", nullable = false)
    @NotNull
    Counterparty consignor;

    /**
     * Производитель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "producer_id")
    Counterparty producer;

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
     * Покупатель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "customer_id")
    Counterparty customer;

    /**
     * Условие отгрузки (справочник КССС «Условия отгрузки»).
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id", nullable = false)
    @NotNull
    ShipmentCondition shipmentCondition;

    /**
     * Страна назначения (код справочника КССС «Страны»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_country_id")
    Country destinationCountry;

    /**
     * Экспортер (код справочника КССС «Контрагенты»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exporter_id")
    Counterparty exporter;

    /**
     * Договор с перевозчиком (транспортировка).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportation_contract_id")
    Contract transportationContract;

    /**
     * Плательщик тарифа на транспортировку (код справочника КССС «Контрагенты»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportation_tariff_payer_id")
    Counterparty transportationTariffPayer;

    /**
     * Массив участков недропользования с объемами.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "planBatch", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<SubsoilTractVolume> subsoilTractVolumes = new ArrayList<>();

    /**
     * Признак удаления.
     */
    @Column(name = "deleted", nullable = false)
    boolean deleted;

    /**
     * Заказ на транспортировку (ТН).
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportation_order_id")
    TransportationOrder transportationOrder;

    /**
     * Комплект документов на транспортировку.
     */
    @OneToOne
    @JoinColumn(name = "shipping_document_id")
    ShippingDocument shippingDocument;

    /**
     * Полная грузовая таможенная декларация (ПГТД).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ccd_id")
    CustomCargoDeclaration customCargoDeclaration;

    /**
     * Временная грузовая таможенная декларация (ВГТД).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "temporary_custom_declaration_id")
    CustomCargoDeclaration temporaryCustomCargoDeclaration;

    /**
     * Срок оформления ГТД.
     */
    @Column(name = "ccd_registration_term")
    LocalDate customCargoDeclarationRegistrationTerm;

    /**
     * Номер позиции в порту.
     */
    @Column(name = "port_position_number")
    //TODO: replace with tankerload
    String portPositionNumber;

    /**
     * Дата начала отгрузки.
     */
    @Column(name = "shipping_date_since")
    //TODO: replace with tankerload
    LocalDate shippingDateSince;

    /**
     * Дата окончания отгрузки.
     */
    @Column(name = "shipping_date_till")
    //TODO: replace with tankerload
    LocalDate shippingDateTill;

    /**
     * Примечание.
     */
    @Column(name = "note")
    String note;

    /**
     * Доверенность в заказе на транспортировку.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportation_order_authority_document_id")
    AuthorityDocument transportationOrderAuthorityDocument;

    /**
     * Доверенность в подтверждении НПЗ.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "refinery_confirmation_authority_document_id")
    AuthorityDocument refineryConfirmationAuthorityDocument;

    /**
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_place_id")
    SalesPlace salesPlace;

    /**
     * Вид компаундирования.
     */
    @Column(name = "compound_type")
    @Enumerated(EnumType.STRING)
    CompoundType compoundType;

    /**
     * Владелец ресурса, КССС.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_owner_id")
    Counterparty resourceOwner;

    /**
     * Порт отправления (справочник КССС «Транспортные узлы»).
     */
    @ManyToOne
    @JoinColumn(name = "departure_port_id")
    RouteNode departurePort;

    /**
     * Статус готовности документа.
     */
    @Column(name = "readiness_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ReadinessStatus readinessStatus = ReadinessStatus.DRAFT;

    /**
     * Метка времени изменения сущности для целей интеграции.
     */
    @Column(name = "integration_version")
    Instant integrationVersion = Instant.now();

    /**
     * Грузопоток (справочник «Грузопотоки»).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cargo_flow_id")
    CargoFlow cargoFlow;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "parentPlanBatch", orphanRemoval = true)
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    List<RelatedPlanBatch> childPlanBatches = new ArrayList<>();

    /**
     * Владелец графика (для плановых партий: Тип груза = Нефть, Рынок = Экспорт, ХО с транспортировкой).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_owner_id")
    Counterparty scheduleOwner;

    /**
     * Получатель услуги по контракту (для плановых партий: "Агентские нефтепродукты" (внутренний рынок)).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_service_recipient_id")
    Counterparty contractServiceRecipient;

    /**
     * Продавец (код справочника КССС «Контрагенты»).
     * Используется в плановых партиях с типами:
     * Комиссионная нефть с транспортировкой, Комиссионная нефть без транспортировки, Закупочная партия.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    Counterparty seller;

    /**
     * Список внешних кодов документов для плановой партии.
     */
    @OneToMany(mappedBy = "planBatch")
    @Fetch(FetchMode.SELECT)
    @BatchSize(size = DEFAULT_BATCH_SIZE)
    Set<PlanBatchCode> codes = new HashSet<>();

    /**
     * Дата изменения экспортного графика.
     */
    @Column(name = "export_schedule_change_date")
    LocalDate exportScheduleChangeDate;

    /**
     * Номер изменения экспортного графика.
     */
    @Column(name = "export_schedule_change_number")
    String exportScheduleChangeNumber;

    /**
     * Примечание при отсутствии ВГТД.
     */
    @Column(name = "miss_ccd_note")
    String missCustomCargoDeclarationNote;

    public void setSubsoilTractVolumes(Collection<SubsoilTractVolume> subsoilTractVolumes) {
        this.subsoilTractVolumes.clear();

        if (subsoilTractVolumes != null) {
            subsoilTractVolumes.forEach(p -> p.setPlanBatch(this));
            this.subsoilTractVolumes.addAll(subsoilTractVolumes);
        }
    }

    public void setChildPlanBatches(Collection<RelatedPlanBatch> childPlanBatches) {
        this.childPlanBatches.clear();

        if (childPlanBatches != null) {
            this.childPlanBatches.addAll(childPlanBatches);
        }
    }
}
