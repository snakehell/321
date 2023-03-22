package com.icicall.lukoil.superproject.application.externalencodingdictionaries;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionary;
import org.mapstruct.Mapper;

@Mapper
public abstract class ExternalEncodingDictionaryMapper {

    abstract ExternalEncodingDictionaryDto mapToDto(ExternalEncodingDictionary entity);

    abstract ExternalEncodingDictionary mapToEntity(ExternalEncodingDictionaryDto dto);
}
