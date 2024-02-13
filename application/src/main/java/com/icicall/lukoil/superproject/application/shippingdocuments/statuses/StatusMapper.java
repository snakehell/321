package com.icicall.lukoil.superproject.application.shippingdocuments.statuses;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.StatusDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.Status;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class StatusMapper
        extends AbstractEntityMapper<Status, StatusDto, UUID>
        implements DtoMapper<Status, StatusDto> {

    @Override
    protected Status newInstance() {
        return new Status();
    }
}
