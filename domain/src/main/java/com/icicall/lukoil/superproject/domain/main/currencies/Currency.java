package com.icicall.lukoil.superproject.domain.main.currencies;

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
 * Валюты (Справочник КССС "Валюты").
 */
@Entity
@Table(name = "currencies")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Currency {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Сокращенное наименование валюты.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Полное наименование валюты.
     */
    @Column(name = "full_name")
    String fullName;

    /**
     * Внешний код системы КССС.
     */
    @Column(name = "code")
    String code;
}
