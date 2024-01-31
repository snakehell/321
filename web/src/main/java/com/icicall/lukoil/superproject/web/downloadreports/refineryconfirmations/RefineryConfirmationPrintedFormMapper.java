package com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.math.BigDecimal;
import java.time.Month;
import java.time.YearMonth;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations.RefineryConfirmationPrintedFormMapper.MethodNames.CONVERT_DATE_TO_YEAR_MONTH;
import static com.icicall.lukoil.superproject.web.downloadreports.refineryconfirmations.RefineryConfirmationPrintedFormMapper.MethodNames.GET_NET_VOLUME;
import static com.icicall.lukoil.superproject.web.utils.FormatUtils.formatDecimalValue;

@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public abstract class RefineryConfirmationPrintedFormMapper {

    @Mapping(target = "orderNumber", source = "number")
    @Mapping(target = "creationDate", source = "creationDate")
    @Mapping(target = "consignee", source = "consignee.name")
    @Mapping(target = "subConsignee", source = "subConsignee.name")
    @Mapping(target = "producer", source = "producer.name")
    @Mapping(target = "shippingMonth",
            source = "shippingPeriod",
            qualifiedByName = CONVERT_DATE_TO_YEAR_MONTH)
    @Mapping(target = "netVolume",
            source = "quantity",
            qualifiedByName = GET_NET_VOLUME)
    public abstract RefineryConfirmationPrintedForm mapToPrintedForm(TransportationOrderDto order);

    @Named(CONVERT_DATE_TO_YEAR_MONTH)
    protected String convertDateToYearMonth(YearMonth shippingPeriod) {
        Month month = shippingPeriod.getMonth();
        ResourceBundle monthsBundle = ResourceBundle
                .getBundle("com.icicall.lukoil.superproject.web.Months");
        String prepositionalCaseMonth = monthsBundle.getString(month.name() + "_prepositional");
        return prepositionalCaseMonth + " " + shippingPeriod.getYear();
    }

    @Named(GET_NET_VOLUME)
    protected String getNetVolume(BigDecimal quantity) {
        return quantity != null
                ? formatDecimalValue("#,###.###", ',', quantity)
                : null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_DATE_TO_YEAR_MONTH = "convertDateToYearMonth";
        static final String GET_NET_VOLUME = "getNetVolume";
    }
}
