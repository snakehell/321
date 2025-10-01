package com.icicall.lukoil.superproject.domain.main.transportationorders;

import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import com.icicall.lukoil.superproject.domain.main.enums.CompoundType;
import com.icicall.lukoil.superproject.domain.main.enums.Market;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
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
import java.time.YearMonth;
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
     * Порядковый номер изменения подтверждения.
     */
    @Column(name = "confirmation_change_number")
    Integer confirmationChangeNumber;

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
     * Наименование Производителя на дату заказа.
     */
    @Column(name = "producer_name")
    String producerName;

    /**
     * Грузоотправитель (код справочника КССС «Контрагенты»).
     * Компания, планирующая отгрузку.
     */
    @ManyToOne
    @JoinColumn(name = "consignor_id", nullable = false)
    @NotNull
    Counterparty consignor;

    /**
     * Наименование Грузоотправителя на дату заказа.
     */
    @Column(name = "consignor_name")
    String consignorName;

    /**
     * Грузополучатель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "consignee_id")
    Counterparty consignee;

    /**
     * Наименование Грузополучателя на дату заказа.
     */
    @Column(name = "consignee_name")
    String consigneeName;

    /**
     * Субгрузополучатель (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "sub_consignee_id")
    Counterparty subConsignee;

    /**
     * Наименование Субгрузополучателя на дату заказа.
     */
    @Column(name = "sub_consignee_name")
    String subConsigneeName;

    /**
     * Плательщик тарифа на транспортировку (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "tariff_payer_id")
    Counterparty tariffPayer;

    /**
     * Наименование Плательщика тарифа на дату заказа.
     */
    @Column(name = "tariff_payer_name")
    String tariffPayerName;

    /**
     * Экспортер (код справочника КССС «Контрагенты»).
     */
    @ManyToOne
    @JoinColumn(name = "exporter_id")
    Counterparty exporter;

    /**
     * Наименование Экспортера тарифа на дату заказа.
     */
    @Column(name = "exporter_name")
    String exporterName;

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

    /**
     * ID заголовка сохраненного файла печатной формы (бд docs).
     */
    @Column(name = "order_document_header_id", columnDefinition = "uuid")
    UUID uploadDocumentHeaderId;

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
     * Тип выгрузки транспортного заказа.
     */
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
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_place_id")
    SalesPlace salesPlace;

    /**
     * Владелец графика.
     */
    @ManyToOne
    @JoinColumn(name = "schedule_owner_id")
    Counterparty scheduleOwner;

    /**
     * Наименование Владелеца графика на дату заказа.
     */
    @Column(name = "schedule_owner_name")
    String scheduleOwnerName;

    /**
     * Имя подписанта заказа.
     */
    @Column(name = "tr_order_signatory_name")
    String transportationOrderSignatoryName;

    /**
     * Отчество подписанта заказа.
     */
    @Column(name = "tr_order_signatory_middle_name")
    String transportationOrderSignatoryMiddleName;

    /**
     * Фамилия подписанта заказа.
     */
    @Column(name = "tr_order_signatory_last_name")
    String transportationOrderSignatoryLastName;

    /**
     * Номер доверенности подписанта заказа.
     */
    @Column(name = "tr_order_authority_document_number")
    String transportationOrderAuthorityDocumentNumber;

    /**
     * Дата доверенности подписанта заказа.
     */
    @Column(name = "tr_order_authority_document_date")
    LocalDate transportationOrderAuthorityDocumentDate;

    /**
     * Имя подписанта подтверждения НПЗ.
     */
    @Column(name = "ref_confirmation_signatory_name")
    String refineryConfirmationSignatoryName;

    /**
     * Отчество подписанта подтверждения НПЗ.
     */
    @Column(name = "ref_confirmation_signatory_middle_name")
    String refineryConfirmationSignatoryMiddleName;

    /**
     * Фамилия подписанта подтверждения НПЗ.
     */
    @Column(name = "ref_confirmation_signatory_last_name")
    String refineryConfirmationSignatoryLastName;

    /**
     * Номер доверенности подписанта подтверждения НПЗ.
     */
    @Column(name = "ref_confirmation_authority_document_number")
    String refineryConfirmationAuthorityDocumentNumber;

    /**
     * Дата доверенности подписанта подтверждения НПЗ.
     */
    @Column(name = "ref_confirmation_authority_document_date")
    LocalDate refineryConfirmationAuthorityDocumentDate;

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
     * Дата плановой заявки.
     */
    @Column(name = "planned_order_date")
    LocalDate plannedOrderDate;

    /**
     * Номер плановой заявки.
     */
    @Column(name = "planned_order_number")
    String plannedOrderNumber;

    /**
     * Номер корректировки плановой заявки.
     */
    @Column(name = "planned_order_change_number")
    Integer plannedOrderChangeNumber;
}
