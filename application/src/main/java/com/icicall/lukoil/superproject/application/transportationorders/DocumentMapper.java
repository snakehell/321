package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.transportationorders.DocumentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.Document;
import org.mapstruct.Mapper;

@Mapper
public abstract class DocumentMapper implements DtoMapper<Document, DocumentDto> {
}
