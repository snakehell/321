package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.uoms.UomMapper;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(uses = {IncotermsMapper.class, MaterialTechnicalResourceNodeMapper.class, UomMapper.class})
public abstract class ContractPositionMapper extends AbstractEntityMapper<ContractPosition, ContractPositionDto, UUID>
        implements DtoMapper<ContractPosition, ContractPositionDto> {

    @Override
    protected ContractPosition newInstance() {
        return new ContractPosition();
    }
}
