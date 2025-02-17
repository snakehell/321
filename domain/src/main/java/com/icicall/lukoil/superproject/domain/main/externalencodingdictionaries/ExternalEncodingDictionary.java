package com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries;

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
import javax.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Соответствие кодировок справочников.
 */
@Entity
@Table(name = "external_encoding_dictionaries")
@Audited
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ExternalEncodingDictionary {

    /**
     * ID.
     */
    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();

    /**
     * Принадлежность справочника.
     */
    @Column(name = "belonging", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ExternalEncodingDictionaryBelonging belonging;

    /**
     * Внешний код.
     */
    @Column(name = "external_code", nullable = false)
    @NotBlank
    String externalCode;

    /**
     * Описание.
     */
    @Column(name = "description", nullable = false)
    @NotBlank
    String description;

    /**
     * Вид справочника.
     */
    @Column(name = "document_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull
    ExternalEncodingDictionaryDocumentType documentType;

    /**
     * Код справочника.
     */
    @Column(name = "dictionary_code", nullable = false)
    @NotBlank
    String dictionaryCode;
}
