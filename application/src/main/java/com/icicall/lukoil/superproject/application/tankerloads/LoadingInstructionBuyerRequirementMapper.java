package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.buyerrequirements.BuyerRequirementMapper;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionBuyerRequirementDto;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionBuyerRequirement;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = BuyerRequirementMapper.class)
public abstract class LoadingInstructionBuyerRequirementMapper
        extends AbstractEntityMapper<LoadingInstructionBuyerRequirement, LoadingInstructionBuyerRequirementDto, UUID>
        implements DtoMapper<LoadingInstructionBuyerRequirement, LoadingInstructionBuyerRequirementDto> {
    @Override
    protected LoadingInstructionBuyerRequirement newInstance() {
        return new LoadingInstructionBuyerRequirement();
    }
}
