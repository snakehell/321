package com.icicall.lukoil.superproject.domain.main.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import com.icicall.lukoil.superproject.domain.main.transporthubs.TransportHub;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Entity
@Table(name = "transshipment_act_integration_import_settings")
@IdClass(TransshipmentActIntegrationImportSetting.Id.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActIntegrationImportSetting {
    /**
     * Тип действия.
     * RECEIPT (прием)
     * DISPATCH (отгрузка)
     */
    @javax.persistence.Id
    @Column(name = "action_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ActionType actionType;

    /**
     * Фильтр по Кодам типа перемещения (значения разделены ";").
     */
    @javax.persistence.Id
    @Column(name = "cargo_movement_type_keys_filter", nullable = false)
    @NotBlank
    String cargoMovementTypeKeysFilter;

    /**
     * Фильтр по обязательности заполнения поля Номер документа приема.
     */
    @javax.persistence.Id
    @Column(name = "acceptance_transport_number_required_filter", nullable = false)
    boolean acceptanceTransportNumberRequiredFilter;

    /**
     * Фильтр по Кодам КССС подразделения (значения разделены ";").
     */
    @javax.persistence.Id
    @Column(name = "subdivision_codes_filter", nullable = false)
    @NotBlank
    String subdivisionCodesFilter;

    /**
     * Фильтр по Кодам КССС экспортера (значения разделены ";").
     */
    @javax.persistence.Id
    @Column(name = "exporter_codes_filter", nullable = false)
    @NotBlank
    String exporterCodesFilter;

    /**
     * Фильтр по Коду КССС типа транспорта.
     */
    @javax.persistence.Id
    @Column(name = "transport_type_code_filter", nullable = false)
    @NotBlank
    String transportTypeCodeFilter;

    /**
     * Условие отгрузки (справочник КССС «Условия отгрузки»).
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id", nullable = false)
    @NotNull
    ShipmentCondition shipmentCondition;

    /**
     * Пункт перевалки.
     */
    @ManyToOne
    @JoinColumn(name = "transport_hub_id", nullable = false)
    @NotNull
    TransportHub transportHub;

    /**
     * Пункт перевалки (желаемый транспортный узел).
     */
    @ManyToOne
    @JoinColumn(name = "transshipment_point_id")
    RouteNode transshipmentPoint;

    /**
     * Стратегия маппинга.
     */
    @Column(name = "mapping_strategy")
    @Enumerated(EnumType.STRING)
    MappingStrategy mappingStrategy;

    /**
     * Глубина поиска документов предыдущего плеча в месяцах.
     */
    @Column(name = "previous_acts_search_depth", nullable = false)
    int previousActsSearchDepth = 0;

    @Data
    @NoArgsConstructor(onConstructor_ = @Deprecated)
    @AllArgsConstructor
    public static class Id implements Serializable {
        ActionType actionType;
        String cargoMovementTypeKeysFilter;
        boolean acceptanceTransportNumberRequiredFilter;
        String subdivisionCodesFilter;
        String exporterCodesFilter;
        String transportTypeCodeFilter;
    }

    public enum MappingStrategy {
        PARTY_ACT_BASED
    }
}
