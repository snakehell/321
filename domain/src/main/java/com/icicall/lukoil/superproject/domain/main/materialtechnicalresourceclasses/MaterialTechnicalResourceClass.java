package com.icicall.lukoil.superproject.domain.main.materialtechnicalresourceclasses;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Иерархия материалов (Справочник КССС "Классы продуктов и услуг").
 */
@Entity
@Table(name = "material_technical_resource_classes")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class MaterialTechnicalResourceClass {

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
     * Уровень иерархии.
     */
    @Column(name = "level", nullable = false)
    @NotNull
    @ToString.Include
    int level;

    /**
     * Код КССС родительского класса.
     */
    @Column(name = "parent_code")
    String parentCode;

    /**
     * Код SIP.
     */
    @Column(name = "sip")
    String sip;

    /**
     * Комментарий.
     */
    @Column(name = "comment")
    String comment;
}
