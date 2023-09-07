package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocument;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {
        LoadingInstructionDocumentTypeMapper.class
})
public abstract class LoadingInstructionDocumentMapper
        extends AbstractEntityMapper<LoadingInstructionDocument, LoadingInstructionDocumentDto, UUID>
        implements DtoMapper<LoadingInstructionDocument, LoadingInstructionDocumentDto> {

    @Override
    protected LoadingInstructionDocument newInstance() {
        return new LoadingInstructionDocument();
    }
}
