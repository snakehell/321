package com.icicall.lukoil.superproject.domain.main.salesplacessuppludirections;

import com.icicall.lukoil.superproject.domain.main.salesplaces.SalesPlace;
import com.icicall.lukoil.superproject.domain.main.supplydirections.SupplyDirection;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Связка соответствия Района сбыта и Направления поставки.
 */
@Entity
@Table(name = "sales_places_supply_directions")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class SalesPlaceSupplyDirection {
    /**
     * ID.
     */
    @Id
    @Column(columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Район сбыта (код справочника КССС "Районы сбыта").
     */
    @ManyToOne
    @JoinColumn(name = "sales_place_id", nullable = false)
    @NotNull
    SalesPlace salesPlace;

    /**
     * Инкотермс, часть 2 (справочник КССС «Направления поставок»).
     */
    @ManyToOne
    @JoinColumn(name = "supply_direction_id", nullable = false)
    @NotNull
    SupplyDirection supplyDirection;
}
