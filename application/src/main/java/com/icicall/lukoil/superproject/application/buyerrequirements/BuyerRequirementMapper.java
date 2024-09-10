package com.icicall.lukoil.superproject.application.buyerrequirements;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementDto;
import com.icicall.lukoil.superproject.domain.main.buyerrequirements.BuyerRequirement;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class BuyerRequirementMapper
        extends AbstractEntityMapper<BuyerRequirement, BuyerRequirementDto, UUID>
        implements DtoMapper<BuyerRequirement, BuyerRequirementDto> {
    protected BuyerRequirement newInstance() {
        return new BuyerRequirement();
    }
}
