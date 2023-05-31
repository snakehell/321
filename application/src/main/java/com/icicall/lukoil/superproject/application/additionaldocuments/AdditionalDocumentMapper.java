package com.icicall.lukoil.superproject.application.additionaldocuments;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.AdditionalDocumentDto;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocument;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class AdditionalDocumentMapper
        extends AbstractEntityMapper<AdditionalDocument, AdditionalDocumentDto, UUID>
        implements DtoMapper<AdditionalDocument, AdditionalDocumentDto> {

    @Override
    protected AdditionalDocument newInstance() {
        return new AdditionalDocument();
    }
}
