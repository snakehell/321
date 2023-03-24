package com.icicall.lukoil.superproject.common.web.externalencodingdictionaries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/**
 * Соответствие кодировок справочника.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ExternalEncodingDictionaryDto implements Serializable {
    @EqualsAndHashCode.Include
    UUID id;
    ExternalEncodingDictionaryBelonging belonging;
    String externalCode;
    String description;
    ExternalEncodingDictionaryDocumentType documentType;
    String dictionaryCode;
}
