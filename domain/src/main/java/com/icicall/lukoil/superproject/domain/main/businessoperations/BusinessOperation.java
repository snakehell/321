package com.icicall.lukoil.superproject.domain.main.businessoperations;

import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.enums.Market;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Хоз. операция.
 */
@Entity
@Table(name = "business_operations")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class BusinessOperation {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Номер.
     */
    @Column(name = "code", nullable = false, unique = true)
    @EqualsAndHashCode.Include
    @NotBlank
    String code;

    /**
     * Название.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Комментарий.
     */
    @Column(name = "description")
    String description;

    /**
     * Рынок.
     */
    @Column(name = "market")
    @Enumerated(EnumType.STRING)
    Market market;

    /**
     * Тип плановой партии.
     */
    @Column(name = "plan_batch_type")
    @Enumerated(EnumType.STRING)
    PlanBatchType planBatchType;

    /**
     * Типы грузов.
     */
    @ElementCollection
    @CollectionTable(name = "business_operation_cargo_types",
            joinColumns = @JoinColumn(name = "business_operation_id"))
    @Column(name = "cargo_type")
    @Enumerated(EnumType.STRING)
    Set<CargoType> cargoTypes = new HashSet<>();

    /**
     * Условие отгрузки (справочник КССС «Условия отгрузки»).
     */
    @ManyToOne
    @JoinColumn(name = "shipment_condition_id", nullable = false)
    ShipmentCondition shipmentCondition;

    /**
     * Признак транспортировки.
     */
    @Column(name = "transportable", nullable = false)
    boolean transportable;

    /**
     * Признак обязательности пункта назначения.
     */
    @Column(name = "destination_point_required", nullable = false)
    boolean destinationPointRequired;
}
