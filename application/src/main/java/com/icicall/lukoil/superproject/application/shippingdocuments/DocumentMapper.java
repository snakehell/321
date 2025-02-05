package com.icicall.lukoil.superproject.application.shippingdocuments;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.DocumentTextDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.DocumentTextDto.DocumentTextDtoBuilder;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.DocumentText;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper
public abstract class DocumentMapper implements DtoMapper<DocumentText, DocumentTextDto> {

    @AfterMapping
    protected DocumentTextDto resolveType(@MappingTarget DocumentTextDtoBuilder documentTextDtoBuilder,
                                          DocumentText documentText) {
        if (documentText.getType() == DocumentText.Type.PAYMENT_ASSIGNMENT) {
            boolean tariffChanges = Boolean.TRUE.equals(((PaymentDocument) documentText).getTariffChanges());
            if (tariffChanges) {
                documentTextDtoBuilder.type(DocumentTextDto.Type.PAYMENT_ASSIGNMENT_TARIFF_CHANGES);
            }
        }
        return documentTextDtoBuilder.build();
    }
}
