package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocumentType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class LoadingInstructionDocumentTypeMapper
        extends AbstractEntityMapper<LoadingInstructionDocumentType, LoadingInstructionDocumentTypeDto, UUID>
        implements DtoMapper<LoadingInstructionDocumentType, LoadingInstructionDocumentTypeDto> {

    @Override
    protected LoadingInstructionDocumentType newInstance() {
        return new LoadingInstructionDocumentType();
    }
}
