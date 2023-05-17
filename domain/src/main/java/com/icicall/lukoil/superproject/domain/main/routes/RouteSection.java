package com.icicall.lukoil.superproject.domain.main.routes;

import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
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
import java.util.UUID;

/**
 * Секция маршрута.
 */
@Entity
@Table(name = "route_sections")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RouteSection {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Маршрут.
     */
    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    Route route;

    /**
     * Порядковый номер.
     */
    @Column(name = "ordinal")
    Integer ordinal;

    /**
     * Тарифный участок.
     */
    @ManyToOne
    @JoinColumn(name = "tariff_section_id", nullable = false)
    TariffSection tariffSection;
}
