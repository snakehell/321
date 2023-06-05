package com.icicall.lukoil.superproject.application.currencies;

import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import org.mapstruct.Mapper;

@Mapper
public abstract class CurrencyMapper implements DtoMapper<Currency, CurrencyDto> {
}
