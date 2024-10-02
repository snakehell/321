package com.icicall.lukoil.superproject.domain.main.externallinkeddocumenttypes;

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
 * Типы документов (Справочник ИСУ Лукойл).
 */
@Entity
@Table(name = "external_linked_document_types")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ExternalLinkedDocumentType {
    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Наименование.
     */
    @Column(name = "name", nullable = false)
    @NotBlank
    String name;

    /**
     * Код.
     */
    @Column(name = "code", nullable = false)
    @NotBlank
    String code;

    /**
     * Ключевое слово для поиска.
     */
    @Column(name = "search_keyword")
    String searchKeyword;

}
