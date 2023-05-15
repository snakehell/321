package com.icicall.lukoil.superproject.application.externalencodingdictionaries;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.domain.main.externalencodingdictionaries.ExternalEncodingDictionary;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class ExternalEncodingDictionaryMapper
        extends AbstractEntityMapper<ExternalEncodingDictionary, ExternalEncodingDictionaryDto, UUID>
        implements DtoMapper<ExternalEncodingDictionary, ExternalEncodingDictionaryDto> {
    @Override
    protected ExternalEncodingDictionary newInstance() {
        return new ExternalEncodingDictionary();
    }
}
