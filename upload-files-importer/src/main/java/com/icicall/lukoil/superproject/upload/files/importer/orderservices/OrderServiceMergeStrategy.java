package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.shippingdocuments.servicetypes.ServiceTypeService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Builder;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto.Fields;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServiceType;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceMergeStrategy implements DtoMergeStrategy<Collection<ServiceDto>, OrderServicesData> {
    ResourceBundle filesImporterMessagesBundle;
    CounterpartyService counterpartyService;
    ServiceTypeService serviceTypeService;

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
                     @NonNull BigDecimal cargoVolumeMultiplier) {
        YearMonth shippingPeriod = Optional.ofNullable(dto.getPeriod())
                .map(ConversionUtils::convertUploadedToDate)
                .map(YearMonth::from)
                .orElse(null);
        orderService.setShippingPeriod(shippingPeriod);

        Optional<String> serviceProviderCode = ConversionUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf);
        Optional<Counterparty> foundServiceProvider =
                serviceProviderCode.flatMap(c -> counterpartyService.findByCode(c, TN));

        if (foundServiceProvider.isPresent()) {
            orderService.setServiceProvider(foundServiceProvider.get());
        } else if (serviceProviderCode.isPresent()) {
            val code = serviceProviderCode.get();
            status.addError(Category.MISSING_MAPPING,
                    Fields.serviceProviderId,
                    code,
                    format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), code));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.serviceProviderId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.serviceProviderId));
        }

        Optional<String> serviceTypeCode = ConversionUtils.convertToInteger(dto.getServiceTypeId())
                .map(String::valueOf);
        Optional<ServiceType> foundServiceType = serviceTypeCode.flatMap(serviceTypeService::findByCode);

        if (foundServiceType.isPresent()) {
            orderService.setServiceType(foundServiceType.get());
        } else if (serviceTypeCode.isPresent()) {
            val code = serviceTypeCode.get();
            status.addError(Category.MISSING_ENTITY,
                    Fields.serviceTypeId,
                    code,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), code));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.serviceTypeId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.serviceTypeId));
        }

        Optional<BigDecimal> quantityIn = ConversionUtils.convertToBigDecimal(dto.getInput());
        if (quantityIn.isPresent()) {
            orderService.setQuantityIn(quantityIn.get().multiply(cargoVolumeMultiplier));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.input,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.input));
        }

        Optional<BigDecimal> quantityOut = ConversionUtils.convertToBigDecimal(dto.getOutput());
        if (quantityOut.isPresent()) {
            orderService.setQuantityOut(quantityOut.get().multiply(cargoVolumeMultiplier));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.output,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.output));
        }

        Optional<BigDecimal> losses = ConversionUtils.convertToBigDecimal(dto.getServiceLoss());
        if (losses.isPresent()) {
            orderService.setLosses(losses.get().multiply(cargoVolumeMultiplier));
        } else {
            orderService.setLosses(null);
        }

        Optional<BigDecimal> lossesRate = ConversionUtils.convertToBigDecimal(dto.getServiceLossRate());
        if (lossesRate.isPresent()) {
            orderService.setLossesRate(lossesRate.get());
        } else {
            orderService.setLossesRate(null);
        }
    }
}
