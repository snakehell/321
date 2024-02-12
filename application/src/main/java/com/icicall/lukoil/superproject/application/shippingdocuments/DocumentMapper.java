package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.DocumentTextDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import org.mapstruct.Mapper;

@Mapper
public abstract class DocumentMapper implements DtoMapper<DocumentText, DocumentTextDto> {
}
