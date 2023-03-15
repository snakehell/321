package com.icicall.lukoil.superproject.domain.main.businessoperations;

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
 * Хоз. операция (Справочник КССС "Хоз. операции").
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
    UUID uuid = UUID.randomUUID();

    /**
     * Код КССС.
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
}
