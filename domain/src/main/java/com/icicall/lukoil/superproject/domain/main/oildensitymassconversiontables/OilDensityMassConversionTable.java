package com.icicall.lukoil.superproject.domain.main.oildensitymassconversiontables;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Справочник таблиц пересчета плотности и баррелей для нефти.
 */
@Entity
@Table(name = "oil_density_mass_conversion_tables")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OilDensityMassConversionTable {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Наименование таблицы конвертации.
     */
    @Column(name = "name")
    @NotBlank
    String name;
    /**
     * Код таблицы конвертации.
     */
    @Column(name = "code")
    @NotBlank
    String code;
}
