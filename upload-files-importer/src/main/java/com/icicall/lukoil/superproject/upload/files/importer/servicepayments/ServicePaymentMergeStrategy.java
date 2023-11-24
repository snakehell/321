package com.icicall.lukoil.superproject.upload.files.importer.servicepayments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.currencies.CurrencyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.transportationorders.servicetypes.ServiceTypeService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.enums.Unit;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServiceType;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServicePaymentMergeStrategy
        implements DtoMergeStrategy<Collection<ServicePaymentDto>, ServicePaymentsData> {
    ResourceBundle filesImporterMessagesBundle;
    CounterpartyService counterpartyService;
    MaterialTechnicalResourceService mtrService;
    ServiceTypeService serviceTypeService;
    CurrencyService currencyService;
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void merge(Collection<ServicePaymentDto> dto,
                      ServicePaymentsData entity,
                      Builder<ServicePaymentsData> status) {
        dto.forEach(servicePaymentDto -> merge(entity, servicePaymentDto, status));
    }

    private void merge(ServicePaymentsData entity, ServicePaymentDto dto, Builder<ServicePaymentsData> status) {
        Optional<Counterparty> serviceProvider = ConversionUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf)
                .flatMap(c -> counterpartyService.findByCode(c, ExternalEncodingDictionaryBelonging.TN));
        if (serviceProvider.isEmpty()) {
            status.addValidationError(ServicePaymentDto.Fields.serviceProviderId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getServiceProviderId()));
        }

        Optional<Integer> serviceProviderOrderNumber =
                ConversionUtils.convertToInteger(dto.getServiceProviderOrderNumber());
        if (serviceProviderOrderNumber.isEmpty()) {
            status.addValidationError(ServicePaymentDto.Fields.serviceProviderOrderNumber,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        Optional<Integer> serviceOrderNumber = ConversionUtils.convertToInteger(dto.getServiceOrderNumber());
        if (serviceOrderNumber.isEmpty()) {
            status.addValidationError(ServicePaymentDto.Fields.serviceOrderNumber,
                    filesImporterMessagesBundle.getString(REQUIRED_FIELD));
        }

        Optional<ServiceType> serviceType = ConversionUtils.convertToInteger(dto.getServiceId())
                .map(String::valueOf)
                .flatMap(serviceTypeService::findByCode);
        if (serviceType.isEmpty()) {
            status.addValidationError(ServicePaymentDto.Fields.serviceId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getServiceId()));
        }

        if (status.hasErrors()) {
            return;
        }

        Optional<OrderService> foundOrderService = entity.find(serviceProvider.get(),
                serviceProviderOrderNumber.get(),
                serviceOrderNumber.get(),
                serviceType.get());

        if (foundOrderService.isEmpty()) {
            status.addValidationError(Status.Message.Scope.GLOBAL,
                    filesImporterMessagesBundle.getString(UNKNOWN_OBJECT));
            return;
        }

        OrderService orderService = foundOrderService.get();

        Optional<MaterialTechnicalResource> service = ConversionUtils.convertToInteger(dto.getFinancialServiceId())
                .map(String::valueOf)
                .flatMap(c -> mtrService.findByCode(c, ExternalEncodingDictionaryBelonging.TN));
        if (service.isEmpty()) {
            status.addValidationError(ServicePaymentDto.Fields.financialServiceId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getFinancialServiceId()));
            return;
        }

        ServicePayment servicePayment = entity.find(service.get(), orderService);
        fillServicePayment(servicePayment, dto, entity.getCargoVolumeMultiplier(), status, true);

        if (orderService.getServiceType().getAttendantService() != null) {
            ServicePayment relatedServicePayment = entity.findRelatedServicePayment(orderService, servicePayment);
            fillServicePayment(relatedServicePayment, dto, entity.getCargoVolumeMultiplier(), status, false);
        }
    }

    //TODO: refactor!
    private void fillServicePayment(ServicePayment servicePayment,
                                    ServicePaymentDto dto,
                                    BigDecimal cargoVolumeMultiplier,
                                    Builder<ServicePaymentsData> status,
                                    boolean fixErrors) {
        servicePayment.setQuantityIn(convertToVolume(dto.getInput(), cargoVolumeMultiplier));
        servicePayment.setQuantityOut(convertToVolume(dto.getOutput(), cargoVolumeMultiplier));
        servicePayment.setPaymentSum(convertToVolume(dto.getPaymentSum()));
        servicePayment.setTaxSum(convertToVolume(dto.getTax()));
        servicePayment.setTaxRate(ConversionUtils.convertToBigDecimal(dto.getTaxRate())
                .map(p -> p.movePointRight(2))
                .orElse(BigDecimal.ZERO));
        servicePayment.setTotalSum(convertToVolume(dto.getTotalSum()));
        servicePayment.setTariffRate(convertToVolume(dto.getTariffRate()));

        Optional<Currency> foundCurrency = Optional.ofNullable(dto.getTariffCurrency())
                .map(String::trim)
                .flatMap(c -> currencyService.findByCode(c, ExternalEncodingDictionaryBelonging.TN));
        if (foundCurrency.isPresent()) {
            servicePayment.setCurrency(foundCurrency.get());
        } else {
            if (fixErrors) {
                status.addValidationError(ServicePaymentDto.Fields.tariffCurrency,
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getTariffCurrency()));
            }
        }

        servicePayment.setTariffRate(convertToVolume(dto.getTariffRate(), ConversionUtils.HUNDRED));

        Optional<Unit> foundUnit = Optional.ofNullable(dto.getUnitCode())
                .map(String::trim)
                .map(Unit::valueOf);
        if (foundUnit.isPresent()) {
            servicePayment.setUnit(foundUnit.get());
        } else {
            if (fixErrors) {
                status.addValidationError(ServicePaymentDto.Fields.unitCode,
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getUnitCode()));
            }
        }

        Optional<BigDecimal> length = ConversionUtils.convertToBigDecimal(dto.getServiceLength());
        if (length.isPresent()) {
            servicePayment.setServiceLength(length.get());
        } else {
            servicePayment.setServiceLength(null);
        }

        if (StringUtils.hasText(dto.getCalcHead())) {
            servicePayment.setHeadLossCalculated("Y".equalsIgnoreCase(dto.getCalcHead().trim()));
        }

        servicePayment.setStartDate(ConversionUtils.convertToExistLocalDate(dto.getStartDate(), dateFormatter));

        Optional<Integer> documentTypeId = ConversionUtils.convertToInteger(dto.getDocumentTypeId());
        if (documentTypeId.isPresent()) {
            servicePayment.setDocumentTypeId(documentTypeId.get());
        } else {
            servicePayment.setDocumentTypeId(null);
        }

        Optional<Integer> paymentAssignmentOrderNumber =
                ConversionUtils.convertToInteger(dto.getPaymentAssignmentOrderNumber());
        if (paymentAssignmentOrderNumber.isPresent()) {
            servicePayment.setPaymentAssignmentOrderNumber(paymentAssignmentOrderNumber.get());
        } else {
            servicePayment.setPaymentAssignmentOrderNumber(null);
        }
        servicePayment.setDeleted(false);
    }

    private BigDecimal convertToVolume(@NotBlank String text) {
        return ConversionUtils.convertToExistBigDecimal(text);
    }

    private BigDecimal convertToVolume(@NotBlank String text, BigDecimal multiplier) {
        return convertToVolume(text).multiply(multiplier);
    }
}
