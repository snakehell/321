package com.icicall.lukoil.superproject.domain.main.customcargodeclarations;

import com.icicall.lukoil.superproject.domain.main.enums.DeclarationTermType;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.envers.Audited;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Типы таможенных деклараций (Справочник ИСУ Лукойл "Типы ГТД").
 */
@Entity
@Table(name = "custom_declaration_types")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CustomDeclarationType {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    /**
     * Код типа таможенной декларации.
     */
    @Column(name = "code", nullable = false, unique = true)
    @NotBlank
    @EqualsAndHashCode.Include
    String code;

    /**
     * Наименование типа таможенной декларации.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Вид таможенной декларации (временная/полная).
     */
    @Column(name = "term_type")
    @Enumerated(EnumType.STRING)
    DeclarationTermType termType;
}
