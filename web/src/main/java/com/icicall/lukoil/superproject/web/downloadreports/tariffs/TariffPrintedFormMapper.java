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
    @Mapping(target = "startDate", source = "startDate", qualifiedByName = "extractStartDate")
    @Mapping(target = "serviceName", source = "serviceTypeName")
    @Mapping(target = "serviceProvider", source = "serviceProviderName")
    public abstract TariffsPrintedForm toPrintedForm(TariffReportDto dto);

    @Named("extractStartDate")
    Date extractStartDate(LocalDate startDate) {
        if (startDate == null) {
            return null;
        }

        return DateUtils.convertToDate(startDate);
    }
}
