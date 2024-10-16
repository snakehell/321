package com.icicall.lukoil.superproject.application.uploads.shippingdocuments;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.uploads.shippingdocuments.ShippingDocumentUploadDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentUpload;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class ShippingDocumentUploadMapper
        extends AbstractEntityMapper<ShippingDocumentUpload, ShippingDocumentUploadDto, UUID>
        implements DtoMapper<ShippingDocumentUpload, ShippingDocumentUploadDto> {

    @Override
    protected ShippingDocumentUpload newInstance() {
        return new ShippingDocumentUpload();
    }
}
