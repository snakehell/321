package com.icicall.lukoil.superproject.domain.main.shipmentconditions;

import com.icicall.lukoil.superproject.domain.main.enums.TransportationType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Условия отгрузки (Справочник КССС "Условия отгрузки").
 */
@Entity
@Table(name = "shipment_conditions")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class ShipmentCondition {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Код КССС.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    String code;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Признак отображения в выборке.
     */
    @Column(name = "visible", nullable = false)
    @NotNull
    boolean visible;

    /**
     * Тип транспортировки.
     */
    @Column(name = "transportation_type", nullable = false)
    @Enumerated(EnumType.STRING)
    TransportationType transportationType;
}
