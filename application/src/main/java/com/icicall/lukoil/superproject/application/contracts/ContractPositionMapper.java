package com.icicall.lukoil.superproject.application.contracts;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeMapper;
import com.icicall.lukoil.superproject.application.uoms.UomMapper;
import com.icicall.lukoil.superproject.common.contracts.ContractPositionDto;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import org.mapstruct.Mapper;

@Mapper(uses = {IncotermsMapper.class, MaterialTechnicalResourceNodeMapper.class, UomMapper.class})
public abstract class ContractPositionMapper implements DtoMapper<ContractPosition, ContractPositionDto> {
}
