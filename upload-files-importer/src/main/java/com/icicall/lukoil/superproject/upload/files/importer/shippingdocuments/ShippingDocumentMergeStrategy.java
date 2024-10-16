package com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments;

import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.application.shippingdocuments.paymenttypes.PaymentTypeService;
import com.icicall.lukoil.superproject.application.shippingdocuments.statuses.StatusService;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.UploadResult.Category;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto.Fields;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentType;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.Status;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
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
import java.time.YearMonth;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Supplier;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils.THOUSAND;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShippingDocumentMergeStrategy implements DtoMergeStrategy<OrderDto, ShippingDocument> {
    ResourceBundle filesImporterMessagesBundle;
    StatusService statusService;
    PaymentTypeService paymentTypeService;
    RouteService routeService;

    @Override
    public void merge(OrderDto dto, ShippingDocument entity, UploadResult.Builder<ShippingDocument> status) {
        if (!StringUtils.hasText(entity.getExternalCode())) {
            entity.setExternalCode(ConversionUtils.convertToExistInteger(dto.getOrderId()).toString());
        }

        Optional<String> statusCode = ConversionUtils.convertToInteger(dto.getStatusId())
                .map(String::valueOf);
        Optional<Status> foundStatus = statusCode.flatMap(statusService::findByCode);

        if (foundStatus.isPresent()) {
            entity.setStatus(foundStatus.get());
        } else if (statusCode.isPresent()) {
            val code = statusCode.get();
            status.addError(Category.MISSING_ENTITY,
                    Fields.statusId,
                    code,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), code));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.statusId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.statusId));
        }

        if (StringUtils.hasText(dto.getPaymentAssignmentNumber())) {
            entity.setPaymentAssignmentNumber(dto.getPaymentAssignmentNumber().strip());
        }

        if (StringUtils.hasText(dto.getOrderDate())) {
            LocalDate date = ConversionUtils.convertUploadedToDate(dto.getOrderDate());
            if (date != null) {
                entity.setPaymentAssignmentDate(date);
            } else {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.orderDate,
                        dto.getOrderDate(),
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.orderDate));
            }
        }

        entity.setPlanPaymentDate(ConversionUtils.convertUploadedToDate(dto.getPaymentPlanDate()));

        Optional<String> paymentTypeCode = ConversionUtils.convertToInteger(dto.getPaymentConditionId())
                .map(String::valueOf);
        Optional<PaymentType> foundPaymentType = paymentTypeCode.flatMap(paymentTypeService::findByCode);

        if (foundPaymentType.isPresent()) {
            entity.setPaymentType(foundPaymentType.get());
        } else if (paymentTypeCode.isPresent()) {
            val code = paymentTypeCode.get();
            status.addError(Category.MISSING_ENTITY,
                    Fields.paymentConditionId,
                    code,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), code));
        } else {
            entity.setPaymentType(null);
        }

        if (StringUtils.hasText(dto.getRouteTelegramNumber())) {
            entity.setRouteTelegramNumber(dto.getRouteTelegramNumber().strip());
        }

        if (StringUtils.hasText(dto.getRouteTelegramCreationDate())) {
            LocalDate date = ConversionUtils.convertUploadedToDate(dto.getRouteTelegramCreationDate());
            if (date != null) {
                entity.setRouteTelegramDate(date);
            } else {
                status.addError(Category.MISSING_REQUIRED_FIELDS,
                        Fields.routeTelegramCreationDate,
                        dto.getRouteTelegramCreationDate(),
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD),
                                Fields.routeTelegramCreationDate));
            }
        }

        if (StringUtils.hasText(dto.getLicence())) {
            entity.setLicence(dto.getLicence().strip());
        } else {
            entity.setLicence(null);
        }

        if (StringUtils.hasText(dto.getDeclaration())) {
            entity.setDeclaration(dto.getDeclaration().strip());
        } else {
            entity.setDeclaration(null);
        }

        Optional<String> routeCode = ConversionUtils.convertToInteger(dto.getRouteId().strip())
                .map(String::valueOf);
        if (routeCode.isPresent()) {
            String code = routeCode.get();
            Supplier<Route> defaultRouteSupplier = () -> {
                String name = Optional.ofNullable(dto.getRoute())
                        .map(String::trim)
                        .orElse(code);
                CargoType cargoType = resolveCargoType(dto);
                return new Route(code, name, cargoType);
            };
            entity.setRoute(routeService.ensure(code, defaultRouteSupplier));
        } else {
            status.addError(Category.MISSING_REQUIRED_FIELDS,
                    Fields.routeId,
                    null,
                    format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD), Fields.routeId));
        }

        if (StringUtils.hasText(dto.getCalcHead())) {
            entity.setHeadLossCalculated("Y".equalsIgnoreCase(dto.getCalcHead().strip()));
        } else {
            entity.setHeadLossCalculated(null);
        }

        YearMonth shippingPeriod = Optional.ofNullable(dto.getTransportationPeriod())
                .map(ConversionUtils::convertUploadedToDate)
                .map(YearMonth::from)
                .orElseGet(() -> entity.getPlanBatch().getShippingPeriod());
        entity.setShippingPeriod(shippingPeriod);

        //TODO: refactor
        TransportationOrder transportationOrder = entity.getPlanBatch().getTransportationOrder();
        if (transportationOrder != null) {
            entity.setDeparturePoint(transportationOrder.getDeparturePoint());
            entity.setDestinationPoint(transportationOrder.getDestinationPoint());
        }

        Optional.ofNullable(dto.getVolume())
                .filter(StringUtils::hasText)
                .flatMap(ConversionUtils::convertToBigDecimal)
                .map(v -> v.multiply(getCargoVolumeMultiplier(resolveCargoType(dto))))
                .ifPresent(entity::setQuantity);
    }

    private CargoType resolveCargoType(OrderDto dto) {
        return  StringUtils.hasText(dto.getMaterialId())
                ? CargoType.OIL_PRODUCT
                : CargoType.OIL;
    }

    //TODO: refactor
    BigDecimal getCargoVolumeMultiplier(CargoType cargoType) {
        return cargoType == CargoType.OIL
                ? THOUSAND
                : BigDecimal.ONE;
    }
}
