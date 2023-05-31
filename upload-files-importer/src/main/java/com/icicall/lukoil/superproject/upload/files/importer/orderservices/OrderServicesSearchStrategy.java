package com.icicall.lukoil.superproject.upload.files.importer.orderservices;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.ServiceDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServicesSearchStrategy implements
        EntitySearchStrategy<Collection<ServiceDto>, OrderServicesData> {
    ResourceBundle filesImporterMessagesBundle;
    TransportationOrderService transportationOrderService;

    @Override
    public OrderServicesData findCorrespondingEntity(Collection<ServiceDto> dto,
                                                     Status.Builder<OrderServicesData> status) {
        Optional<TransportationOrder> found = dto.stream()
                .findFirst()
                .map(ServiceDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf)
                .flatMap(transportationOrderService::findByCode);

        if (found.isPresent()) {
            return new OrderServicesData(found.get());
        }

        String orderId = dto.stream()
                .findFirst()
                .map(ServiceDto::getOrderId)
                .orElse(null);

        status.addValidationError(ServiceDto.Fields.orderId,
                format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId));
        return null;
    }
}
