package com.icicall.lukoil.superproject.domain.main.uploads.filescontent.transshipment;

import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * Данные по актам слива/погрузки с пунктов перевалки/терминалов.
 */
@Entity
@Table(name = "transshipment_act_uploads")
@DiscriminatorValue(TransshipmentActUpload.TYPE)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString
public class TransshipmentActUpload extends UploadDocumentContent {

    static final String TYPE = "TRANSSHIPMENT_ACT_UPLOADS";

    /**
     * Номер документа отгрузки.
     */
    @Column(name = "waybill_number")
    String waybillNumber;

    /**
     * Номер ТС (RC) отгрузки.
     */
    @Column(name = "vehicle_number")
    String vehicleNumber;

    /**
     * Отгружено, т.
     */
    @Column(name = "shipment_amount")
    String shipmentAmount;

    /**
     * Дата отгрузки.
     */
    @Column(name = "shipment_date")
    String shipmentDate;

    /**
     * Номер акта слива (приемного акта).
     */
    @Column(name = "drain_act_number")
    String drainActNumber;

    /**
     * Слито, т.
     */
    @Column(name = "drain_amount")
    String drainAmount;

    /**
     * Дата акта слива (приемного акта).
     */
    @Column(name = "drain_act_date")
    String drainActDate;

    /**
     * Вид ТС слива.
     */
    @Column(name = "drain_vehicle_type")
    String drainVehicleType;

    /**
     * Условие отгрузки приемного акта.
     */
    @Column(name = "drain_shipment_condition_code")
    String drainShipmentConditionCode;

    /**
     * Номер ТС погрузки / наименование танкера, в скобках номер коносамента.
     */
    @Column(name = "loading_vehicle_number")
    String loadingVehicleNumber;

    /**
     * Вид ТС погрузки.
     */
    @Column(name = "loading_vehicle_type")
    String loadingVehicleType;

    /**
     * Номер документа погрузки (коносамента).
     */
    @Column(name = "loading_act_number")
    String loadingActNumber;

    /**
     * Погружено, т.
     */
    @Column(name = "loading_amount")
    String loadingAmount;

    /**
     * Полный вес погрузки.
     */
    @Column(name = "loading_amount_total")
    String loadingAmountTotal;

    /**
     * Дата акта погрузки (коносамета).
     */
    @Column(name = "loading_act_date")
    String loadingActDate;

    /**
     * Условие отгрузки акта погрузки.
     */
    @Column(name = "loading_shipment_condition_code")
    String loadingShipmentConditionCode;

    /**
     * Данные документа погрузки (коносамента).
     */
    @Column(name = "loading_act_number_data")
    String loadingActNumberData;

    /**
     * Распределять все погружаемое кол-во относительно слива.
     * Если погружаемое кол-во меньше слива разница, уйдет в потери.
     */
    @Column(name = "losses_exist")
    String lossesExist;

    /**
     * Номер погрузочной инструкции.
     */
    @Column(name = "loading_instruction")
    String loadingInstruction;

    /**
     * Дата погрузочной инструкции.
     */
    @Column(name = "loading_instruction_date")
    String loadingInstructionDate;

    /**
     * Номер грузовой таможенной декларации.
     */
    @Column(name = "customs_cargo_declaration")
    String customsCargoDeclaration;

    /**
     * Отчет инспектора.
     */
    @Column(name = "inspector_report")
    String inspectorReport;

    /**
     * Cargo manifest (дата штампа).
     */
    @Column(name = "cargo_manifest_stamp_date")
    String cargoManifestStampDate;

    /**
     * Номер контейнера (погрузка).
     */
    @Column(name = "loading_container_number")
    String loadingContainerNumber;

    /**
     * Порт отправления.
     */
    @Column(name = "departure_port_code")
    String departurePortCode;

    /**
     * Порт назначения (наименование).
     */
    @Column(name = "destination_port_code")
    String destinationPortCode;

    /**
     * Код пункта назначения (knote).
     */
    @Column(name = "destination_point_knote")
    String destinationPointKnote;

    /**
     * Код КССС материала.
     */
    @Column(name = "material_code")
    String materialCode;

    /**
     * Код КССС владельца ресурса.
     */
    @Column(name = "resource_owner_code")
    String resourceOwnerCode;

    /**
     * Порядковый номер транспортного плеча.
     */
    @Column(name = "transport_leg")
    String transportLeg;

    /**
     * Операция.
     */
    @Column(name = "operation")
    String operation;

    /**
     * Идентификатор документа отгрузки (ИСУ Поставки).
     */
    @Column(name = "shipment_code")
    String shipmentCode;
    /**
     * Номер МП.
     */
    @Column(name = "route_telegram")
    String routeTelegram;

    /**
     * Узел перевалки.
     */
    @Column(name = "transshipment_point_code")
    String transshipmentPointCode;

    /**
     * Вид транспорта.
     */
    @Column(name = "shipment_condition_code")
    String shipmentConditionCode;

    /**
     * Единица измерения.
     */
    @Column(name = "uom_code")
    String uomCode;

    /**
     * Подобрать отгрузки по FIFO.
     */
    @Column(name = "enabled_fifo")
    String enabledFifo;

    /**
     * Верхний предел даты слива (приемного акта) для поиска существующего акта.
     */
    @Column(name = "drain_till_date")
    String drainTillDate;

    /**
     * Разрешение на изменение актов приема (по умолчанию разрешено).
     */
    @Column(name = "enabled_drain_act_updates")
    String enabledDrainActUpdates;

    /**
     * Разрешение на изменение актов отгрузки (по умолчанию разрешено).
     */
    @Column(name = "enabled_loading_act_updates")
    String enabledLoadingActUpdates;

    /**
     * Признак слива заводской отгрузки в полном объеме (по умолчанию неактивен).
     */
    @Column(name = "enabled_full_drain")
    String enabledFullDrain;

    /**
     * Признак активности проверки пункта назначения актов отгрузки (по умолчанию неактивен).
     */
    @Column(name = "enabled_destination_point_check")
    String enabledDestinationPointCheck;
}
