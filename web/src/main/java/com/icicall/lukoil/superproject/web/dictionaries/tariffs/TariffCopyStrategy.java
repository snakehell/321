package com.icicall.lukoil.superproject.web.dictionaries.tariffs;

import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;

@Mapper
public abstract class TariffCopyStrategy implements CopyStrategy<TariffDto> {
}
