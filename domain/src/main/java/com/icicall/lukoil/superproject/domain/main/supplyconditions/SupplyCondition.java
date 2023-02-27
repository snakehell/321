package com.icicall.lukoil.superproject.domain.main.supplyconditions;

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
 * Условия поставок (Справочник КССС "Условия поставок").
 */
@Entity
@Table(name = "supply_conditions")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public class SupplyCondition {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Код КССС.
     * Поле SUPPLY_COND_ID в таблицах LTRANS.EL_K_SUPPLY_CONDITION.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    String code;

    /**
     * Наименование.
     * Поле INCO1 в таблицах LTRANS.EL_K_SUPPLY_CONDITION.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Описание.
     * Поле BEZEI в таблицах LTRANS.EL_K_SUPPLY_CONDITION.
     */
    @Column(name = "description")
    String description;

    /**
     * Признак активности.
     * Поле S_FLAG в таблицах LTRANS.EL_K_SUPPLY_CONDITION.
     */
    @Column(name = "active")
    boolean active;
}
