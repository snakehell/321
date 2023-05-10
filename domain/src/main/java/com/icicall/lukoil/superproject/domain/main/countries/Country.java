package com.icicall.lukoil.superproject.domain.main.countries;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Страны (Справочник КССС "Страны").
 */
@Entity
@Table(name = "countries")
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Country {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @ToString.Include
    UUID id = UUID.randomUUID();

    /**
     * Код КССС.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    @ToString.Include
    String code;

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    @ToString.Include
    String name;

    /**
     * Наименование (англ).
     */
    @Column(name = "english_name", nullable = false)
    @NotBlank
    String englishName;

    /**
     * ISO 3166-1 alpha-2.
     */
    @Column(name = "iso_alpha_2_code", nullable = false)
    @NotBlank
    String isoAlpha2Code;

    /**
     * ISO 3166-1 alpha-3.
     */
    @Column(name = "iso_alpha_3_code")
    String isoAlpha3Code;
}
