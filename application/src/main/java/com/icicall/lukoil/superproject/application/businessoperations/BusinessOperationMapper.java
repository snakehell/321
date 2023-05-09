package com.icicall.lukoil.superproject.application.businessoperations;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.domain.main.businessoperations.BusinessOperation;
import org.mapstruct.Mapper;

@Mapper
public abstract class BusinessOperationMapper implements DtoMapper<BusinessOperation, BusinessOperationDto> {
}
