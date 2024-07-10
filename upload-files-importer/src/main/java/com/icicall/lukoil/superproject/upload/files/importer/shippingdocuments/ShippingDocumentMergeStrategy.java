package com.icicall.lukoil.superproject.upload.files.importer.shippingdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.routes.RouteService;
import com.icicall.lukoil.superproject.application.shippingdocuments.paymenttypes.PaymentTypeService;
import com.icicall.lukoil.superproject.application.shippingdocuments.statuses.StatusService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.routes.Route;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentType;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.Status;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Supplier;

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
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void merge(OrderDto dto, ShippingDocument entity, Builder<ShippingDocument> status) {
        if (!StringUtils.hasText(entity.getExternalCode())) {
            entity.setExternalCode(ConversionUtils.convertToExistInteger(dto.getOrderId()).toString());
        }

        Optional<Status> foundStatus = ConversionUtils.convertToInteger(dto.getStatusId())
                        .map(String::valueOf)
                        .flatMap(statusService::findByCode);
        if (foundStatus.isPresent()) {
            entity.setStatus(foundStatus.get());
        } else if (StringUtils.hasText(dto.getStatusId())) {
            status.addValidationError(OrderDto.Fields.statusId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getStatusId()));
        } else {
            entity.setStatus(null);
        }

        if (StringUtils.hasText(dto.getPaymentAssignmentNumber())) {
            entity.setPaymentAssignmentNumber(dto.getPaymentAssignmentNumber().trim());
        }

        if (StringUtils.hasText(dto.getOrderDate())) {
            entity.setPaymentAssignmentDate(LocalDate.parse(dto.getOrderDate().trim(), dateFormatter));
        }

        if (StringUtils.hasText(dto.getPaymentPlanDate())) {
            entity.setPlanPaymentDate(LocalDate.parse(dto.getPaymentPlanDate().trim(), dateFormatter));
        } else {
            entity.setPlanPaymentDate(null);
        }

        Optional<PaymentType> foundPaymentType = ConversionUtils.convertToInteger(dto.getPaymentConditionId())
                .map(String::valueOf)
                .flatMap(paymentTypeService::findByCode);
        if (foundPaymentType.isPresent()) {
            entity.setPaymentType(foundPaymentType.get());
        } else if (StringUtils.hasText(dto.getStatusId())) {
            status.addValidationError(OrderDto.Fields.paymentConditionId,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getPaymentConditionId()));
        } else {
            entity.setPaymentType(null);
        }

        if (StringUtils.hasText(dto.getRouteTelegramNumber())) {
            entity.setRouteTelegramNumber(dto.getRouteTelegramNumber().trim());
        }

        if (StringUtils.hasText(dto.getRouteTelegramCreationDate())) {
            entity.setRouteTelegramDate(LocalDate.parse(dto.getRouteTelegramCreationDate().trim(), dateFormatter));
        }

        if (StringUtils.hasText(dto.getLicence())) {
            entity.setLicence(dto.getLicence().trim());
        } else {
            entity.setLicence(null);
        }

        if (StringUtils.hasText(dto.getDeclaration())) {
            entity.setDeclaration(dto.getDeclaration().trim());
        } else {
            entity.setDeclaration(null);
        }

        ConversionUtils.convertToInteger(dto.getRouteId().trim())
                .map(String::valueOf)
                .ifPresent(code -> {
                    Supplier<Route> defaultRouteSupplier = () -> {
                        String name = Optional.ofNullable(dto.getRoute())
                                .map(String::trim)
                                .orElse(code);
                        CargoType cargoType = resolveCargoType(dto);
                        return new Route(code, name, cargoType);
                    };
                    entity.setRoute(routeService.ensure(code, defaultRouteSupplier));
                });

        if (StringUtils.hasText(dto.getCalcHead())) {
            entity.setHeadLossCalculated("Y".equalsIgnoreCase(dto.getCalcHead().trim()));
        } else {
            entity.setHeadLossCalculated(null);
        }

        if (StringUtils.hasText(dto.getTransportationPeriod())) {
            entity.setShippingPeriod(YearMonth.from(
                    LocalDate.parse(dto.getTransportationPeriod().trim(), dateFormatter)));
        } else {
            entity.setShippingPeriod(entity.getPlanBatch().getShippingPeriod());
        }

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
