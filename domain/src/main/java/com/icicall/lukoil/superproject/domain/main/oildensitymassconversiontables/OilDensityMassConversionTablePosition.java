package com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Таблица пересчета плотности и баррелей для нефти.
 */
@Entity
@Table(name = "oil_density_mass_conversion_table_positions")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OilDensityMassConversionTablePosition {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Номер таблицы конвертации.
     */
    @ManyToOne
    @JoinColumn(name = "oil_density_mass_conversion_table_id", nullable = false)
    @NotNull
    OilDensityMassConversionTable oilDensityMassConversionTable;

    /**
     * Плотность при 20 гр.
     */
    @Column(name = "density_20", nullable = false, precision = 19, scale = 1)
    @NotNull
    BigDecimal density20;

    /**
     * Плотность при 15 гр.
     */
    @Column(name = "density_15", precision = 19, scale = 2)
    BigDecimal density15;

    /**
     * Плотность нефти в градусах API.
     */
    @Column(name = "oil_density_at_degree_api", nullable = false, precision = 19, scale = 2)
    @NotNull
    BigDecimal oilDensityAtDegreeApi;

    /**
     * Коэффициент расчета в баррели.
     */
    @Column(name = "kbbl", nullable = false, precision = 19, scale = 4)
    @NotNull
    BigDecimal kbbl;
}
