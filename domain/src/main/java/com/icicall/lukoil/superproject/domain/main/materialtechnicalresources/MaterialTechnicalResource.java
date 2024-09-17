package com.icicall.lukoil.superproject.domain.main.materialtechnicalresources;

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
import java.util.UUID;

/**
 * Материалы (Справочник КССС "ТМЦ и услуги").
 */
@Entity
@Table(name = "material_technical_resources")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class MaterialTechnicalResource {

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
     * Полное наименование.
     */
    @Column(name = "full_name")
    String fullName;

    /**
     * Наименование (англ).
     */
    @Column(name = "english_name")
    String englishName;

    /**
     * Код КССС родительского класса (справочник КССС "Классы продуктов и услуг").
     */
    @Column(name = "material_class_code")
    String materialClassCode;

    /**
     * Наименование нормативного документа (ГОСТ...).
     */
    @Column(name = "regulatory_document")
    String regulatoryDocument;

    /**
     * Признак активности.
     */
    @Column(name = "active")
    boolean active;

    /**
     * Признак доступности для выбора в чузере.
     */
    @Column(name = "selectable")
    boolean selectable = false;

    /**
     * Признак доступности в выпадающих списках поля "Груз" в редакторе и фильтре
     * ПП для нефтепродуктов.
     */
    @Column(name = "available_for_planning", nullable = false)
    boolean availableForPlanning = false;
}
