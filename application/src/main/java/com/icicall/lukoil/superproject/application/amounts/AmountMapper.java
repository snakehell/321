package com.icicall.lukoil.superproject.application.amounts;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.domain.main.Amount;
import org.mapstruct.Mapper;

@Mapper
public abstract class AmountMapper implements DtoMapper<Amount, AmountDto> {
}
