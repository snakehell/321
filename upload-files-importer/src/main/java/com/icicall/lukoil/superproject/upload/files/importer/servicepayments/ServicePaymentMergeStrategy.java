package com.icicall.lukoil.superproject.upload.files.importer.servicepayments;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.application.currencies.CurrencyService;
import com.icicall.lukoil.superproject.application.materialtechnicalresources.MaterialTechnicalResourceService;
import com.icicall.lukoil.superproject.application.shippingdocuments.servicetypes.ServiceTypeService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto.Fields;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import com.icicall.lukoil.superproject.domain.main.enums.Unit;
import com.icicall.lukoil.superproject.domain.main.materialtechnicalresources.MaterialTechnicalResource;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.OrderService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServiceType;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.common.uploads.UploadResult.Category.MISSING_MAPPING;
import static com.icicall.lukoil.superproject.common.uploads.UploadResult.Category.MISSING_REQUIRED_FIELDS;
import static com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging.TN;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_EXTERNAL_CODE_MAPPING;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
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

    @Override
    public void merge(Collection<ServicePaymentDto> dto,
                      ServicePaymentsData entity,
                      UploadResult.Builder<ServicePaymentsData> status) {
        dto.forEach(servicePaymentDto -> merge(entity, servicePaymentDto, status));
    }

    private void merge(ServicePaymentsData entity,
                       ServicePaymentDto dto,
                       UploadResult.Builder<ServicePaymentsData> status) {
        Optional<String> serviceProviderCode = ConversionUtils.convertToInteger(dto.getServiceProviderId())
                .map(String::valueOf);
        Optional<Counterparty> serviceProvider =
                serviceProviderCode.flatMap(c -> counterpartyService.findByCode(c, TN));

        if (serviceProvider.isEmpty()) {
            if (serviceProviderCode.isPresent()) {
                val code = serviceProviderCode.get();
                status.addError(Category.MISSING_MAPPING,
                        Fields.serviceProviderId,
                        code,
                        format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), code));
            } else {
                status.addError(MISSING_REQUIRED_FIELDS,
                        Fields.serviceProviderId,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD),
                                Fields.serviceProviderId));
            }
        }

        Optional<Integer> serviceProviderOrderNumber =
                ConversionUtils.convertToInteger(dto.getServiceProviderOrderNumber());
        if (serviceProviderOrderNumber.isEmpty()) {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.serviceProviderOrderNumber,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD),
                            Fields.serviceProviderOrderNumber));
        }

        Optional<Integer> serviceOrderNumber = ConversionUtils.convertToInteger(dto.getServiceOrderNumber());
        if (serviceOrderNumber.isEmpty()) {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.serviceOrderNumber,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.serviceOrderNumber));
        }

        Optional<String> serviceTypeCode = ConversionUtils.convertToInteger(dto.getServiceId())
                .map(String::valueOf);
        Optional<ServiceType> serviceType = serviceTypeCode.flatMap(serviceTypeService::findByCode);
        if (serviceType.isEmpty()) {
            if (serviceTypeCode.isPresent()) {
                val code = serviceTypeCode.get();
                status.addError(Category.MISSING_ENTITY,
                        Fields.serviceId,
                        code,
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), code));
            } else {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.serviceId,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.serviceId));
            }
        }

        if (status.hasErrors()) {
            return;
        }

        Optional<OrderService> foundOrderService = entity.find(serviceProvider.get(),
                serviceProviderOrderNumber.get(),
                serviceOrderNumber.get(),
                serviceType.get());

        if (foundOrderService.isEmpty()) {
            status.addError(Category.MISSING_ENTITY, format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT)));
            return;
        }

        OrderService orderService = foundOrderService.get();

        Optional<String> sourceServiceCode = ConversionUtils.convertToInteger(dto.getFinancialServiceId())
                .map(String::valueOf);
        Optional<MaterialTechnicalResource> service = sourceServiceCode.flatMap(c -> mtrService.findByCode(c, TN));
        if (service.isEmpty()) {
            if (sourceServiceCode.isPresent()) {
                val code = sourceServiceCode.get();
                status.addError(Category.MISSING_MAPPING,
                        Fields.financialServiceId,
                        code,
                        format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), code));
            } else {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.financialServiceId,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD),
                                Fields.financialServiceId));
            }
            return;
        }

        ServicePayment servicePayment = entity.find(sourceServiceCode.get(), orderService);

        servicePayment.setService(service.get());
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
                                    UploadResult.Builder<ServicePaymentsData> status,
                                    boolean fixErrors) {
        Optional<BigDecimal> quantityIn = ConversionUtils.convertToBigDecimal(dto.getInput());
        if (quantityIn.isPresent()) {
            servicePayment.setQuantityIn(quantityIn.get().multiply(cargoVolumeMultiplier));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.input,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.input));
        }

        Optional<BigDecimal> quantityOut = ConversionUtils.convertToBigDecimal(dto.getOutput());
        if (quantityOut.isPresent()) {
            servicePayment.setQuantityOut(quantityOut.get().multiply(cargoVolumeMultiplier));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.output,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.output));
        }

        Optional<BigDecimal> paymentSum = ConversionUtils.convertToBigDecimal(dto.getPaymentSum());
        if (paymentSum.isPresent()) {
            servicePayment.setPaymentSum(paymentSum.get());
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.paymentSum,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.paymentSum));
        }

        Optional<BigDecimal> taxSum = ConversionUtils.convertToBigDecimal(dto.getTax());
        if (taxSum.isPresent()) {
            servicePayment.setTaxSum(taxSum.get());
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.tax,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tax));
        }

        servicePayment.setTaxRate(ConversionUtils.convertToBigDecimal(dto.getTaxRate())
                .map(p -> p.movePointRight(2))
                .orElse(BigDecimal.ZERO));

        Optional<BigDecimal> totalSum = ConversionUtils.convertToBigDecimal(dto.getTotalSum());
        if (totalSum.isPresent()) {
            servicePayment.setTotalSum(totalSum.get());
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.totalSum,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.totalSum));
        }

        Optional<BigDecimal> tariffRate = ConversionUtils.convertToBigDecimal(dto.getTariffRate());
        if (tariffRate.isPresent()) {
            servicePayment.setTariffRate(tariffRate.map(p -> p.movePointRight(2))
                    .get());
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.tariffRate,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.tariffRate));
        }

        Optional<String> currencyCode = Optional.ofNullable(dto.getTariffCurrency())
                .map(String::trim);
        Optional<Currency> foundCurrency = currencyCode.flatMap(c -> currencyService.findByCode(c, TN));

        if (foundCurrency.isPresent()) {
            servicePayment.setCurrency(foundCurrency.get());
        } else {
            if (fixErrors) {
                if (currencyCode.isPresent()) {
                    val code = currencyCode.get();
                    status.addError(Category.MISSING_MAPPING,
                            Fields.tariffCurrency,
                            code,
                            format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), code));
                } else {
                    status.addError(Category.MISSING_REQUIRED_FIELDS,
                            Fields.tariffCurrency,
                            null,
                            format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD),
                                    Fields.tariffCurrency));
                }
            }
        }

        Optional<String> unitCode = Optional.ofNullable(dto.getUnitCode())
                .map(String::trim);
        Optional<Unit> foundUnit = unitCode.flatMap(Unit::find);
        if (foundUnit.isPresent()) {
            servicePayment.setUnit(foundUnit.get());
        } else {
            if (fixErrors) {
                if (unitCode.isPresent()) {
                    val code = unitCode.get();
                    status.addError(MISSING_MAPPING,
                            Fields.unitCode,
                            code,
                            format(filesImporterMessagesBundle.getString(MISSING_EXTERNAL_CODE_MAPPING), code));
                } else {
                    status.addError(MISSING_REQUIRED_FIELDS,
                            Fields.unitCode,
                            null,
                            format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.unitCode));
                }
            }
        }

        servicePayment.setServiceLength(ConversionUtils.convertToBigDecimal(dto.getServiceLength())
                .orElse(null));

        if (StringUtils.hasText(dto.getCalcHead())) {
            servicePayment.setHeadLossCalculated("Y".equalsIgnoreCase(dto.getCalcHead().strip()));
        } else {
            status.addError(MISSING_REQUIRED_FIELDS,
                    Fields.calcHead,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.calcHead));
        }

        LocalDate date = ConversionUtils.convertUploadedToDate(dto.getStartDate());
        if (date != null) {
            servicePayment.setStartDate(date);
        } else {
            status.addError(MISSING_REQUIRED_FIELDS,
                    Fields.startDate,
                    dto.getStartDate(),
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.startDate));
        }

        servicePayment.setDocumentTypeId(ConversionUtils.convertToInteger(dto.getDocumentTypeId())
                .orElse(null));

        servicePayment.setPaymentAssignmentOrderNumber(
                ConversionUtils.convertToInteger(dto.getPaymentAssignmentOrderNumber())
                        .orElse(null));

        servicePayment.setDeleted(false);
    }
}
