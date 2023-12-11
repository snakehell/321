package com.icicall.lukoil.superproject.web.cargomovement;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public abstract class TransshipmentActAdditionalDocumentsCopyStrategy implements CopyStrategy<AdditionalDocumentDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    public abstract AdditionalDocumentDto copy(AdditionalDocumentDto source);
}
