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

    @Id
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    UUID id = UUID.randomUUID();

    @Column(name = "belonging", nullable = false)
    @Enumerated(EnumType.STRING)
    ExternalEncodingDictionaryBelonging belonging;

    @Column(name = "external_code", nullable = false)
    String externalCode;

    @Column(name = "description", nullable = false)
    String description;

    @Column(name = "document_type", nullable = true)
    @Enumerated(EnumType.STRING)
    ExternalEncodingDictionaryDocumentType documentType;

    @Column(name = "ksss_code", nullable = true)
    String ksssCode;
}
