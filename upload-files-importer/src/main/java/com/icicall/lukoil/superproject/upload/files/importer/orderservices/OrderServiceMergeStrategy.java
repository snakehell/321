package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.transportationorders.servicetypes.ServiceTypeService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServiceType;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceMergeStrategy implements DtoMergeStrategy<Collection<ServiceDto>, OrderServicesData> {
    ResourceBundle filesImporterMessagesBundle;
    CounterpartyService counterpartyService;
    ServiceTypeService serviceTypeService;
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void merge(Collection<ServiceDto> dto, OrderServicesData entity, Builder<OrderServicesData> status) {
        dto.forEach(serviceDto -> {
            OrderService orderService = entity.find(serviceDto);
            map(orderService, serviceDto, status, entity.getCargoVolumeMultiplier());
        });
    }

    private void map(OrderService orderService,
                     ServiceDto dto,
                     Builder<OrderServicesData> status,
                     BigDecimal cargoVolumeMultiplier) {
        if (StringUtils.hasText(dto.getPeriod())) {
            YearMonth shippingPeriod = YearMonth.from(
                    ConversionUtils.convertToExistLocalDate(dto.getPeriod(), dateFormatter));
            orderService.setShippingPeriod(shippingPeriod);
        } else {
            orderService.setShippingPeriod(null);
        }

        Optional<Counterparty> foundServiceProvider = ConversionUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf)
                .flatMap(c -> counterpartyService.findByCode(c, ExternalEncodingDictionaryBelonging.TN));
        if (foundServiceProvider.isPresent()) {
            orderService.setServiceProvider(foundServiceProvider.get());
        } else {
            status.addValidationError(ServiceDto.Fields.serviceProviderId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getServiceProviderId()));
        }

        Optional<ServiceType> foundServiceType = ConversionUtils.convertToInteger(dto.getServiceTypeId())
                .map(String::valueOf)
                .flatMap(serviceTypeService::findByCode);
        if (foundServiceType.isPresent()) {
            orderService.setServiceType(foundServiceType.get());
        } else {
            status.addValidationError(ServiceDto.Fields.serviceTypeId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getServiceTypeId()));
        }

        orderService.setProviderSerialNumber(
                ConversionUtils.convertToExistInteger(dto.getServiceProviderOrderNumber()));
        orderService.setServiceSerialNumber(ConversionUtils.convertToExistInteger(dto.getServiceOrderNumber()));
        orderService.setQuantityIn(convertToVolume(dto.getInput(), cargoVolumeMultiplier));
        orderService.setQuantityOut(convertToVolume(dto.getOutput(), cargoVolumeMultiplier));

        if (StringUtils.hasText(dto.getServiceLoss())) {
            orderService.setLosses(convertToVolume(dto.getServiceLoss(), cargoVolumeMultiplier));
        }

        if (StringUtils.hasText(dto.getServiceLossRate())) {
            orderService.setLossesRate(convertToVolume(dto.getServiceLossRate()));
        }
    }

    private BigDecimal convertToVolume(@NotBlank String text) {
        return ConversionUtils.convertToExistBigDecimal(text);
    }

    private BigDecimal convertToVolume(@NotBlank String text, BigDecimal multiplier) {
        return convertToVolume(text).multiply(multiplier);
    }
}
