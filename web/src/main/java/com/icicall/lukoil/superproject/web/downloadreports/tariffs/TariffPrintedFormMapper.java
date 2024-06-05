package com.icicall.lukoil.superproject.web.downloadreports.tariffs;

import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffsPrintedForm;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.time.LocalDate;
import java.util.Date;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public abstract class TariffPrintedFormMapper {
    @Mapping(target = "code", source = "code")
    @Mapping(target = "startDate", source = "startDate", qualifiedByName = "extractStartDate")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "serviceName", source = "serviceTypeName")
    @Mapping(target = "serviceProvider", source = "serviceProviderName")
    @Mapping(target = "unit", source = "unit")
    @Mapping(target = "currency", source = "currency")
    public abstract TariffsPrintedForm toPrintedForm(TariffReportDto dto);

    @Named("extractStartDate")
    Date extractStartDate(LocalDate startDate) {
        if (startDate == null) {
            return null;
        }

        return DateUtils.convertToDate(startDate);
    }
}
