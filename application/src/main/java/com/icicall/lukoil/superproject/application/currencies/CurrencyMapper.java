package com.icicall.lukoil.superproject.application.currencies;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper
public abstract class CurrencyMapper extends AbstractEntityMapper<Currency, CurrencyDto, UUID>
        implements DtoMapper<Currency, CurrencyDto> {
}
