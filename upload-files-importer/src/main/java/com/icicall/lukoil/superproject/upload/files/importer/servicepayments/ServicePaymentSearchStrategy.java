package com.icicall.lukoil.superproject.upload.files.importer.servicepayments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.OrderService;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT;
import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServicePaymentSearchStrategy implements
        EntitySearchStrategy<Collection<ServicePaymentDto>, ServicePaymentsData> {
    ResourceBundle filesImporterMessagesBundle;
    TransportationOrderService transportationOrderService;

    @Override
    public ServicePaymentsData findCorrespondingEntity(Collection<ServicePaymentDto> dto,
                                                       Status.Builder<ServicePaymentsData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(ServicePaymentDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<TransportationOrder> transportationOrder = orderId.flatMap(transportationOrderService::findByCode);

        Collection<OrderService> orderServices = transportationOrder.map(TransportationOrder::getServices)
                .filter(c -> !c.isEmpty())
                .orElse(Collections.emptyList());

        if (orderServices.isEmpty()) {
            if (transportationOrder.isEmpty()) {
                status.addValidationError(ServicePaymentDto.Fields.orderId,
                        format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.orElse(null)));
                return null;
            }
            status.addValidationError(Status.Message.Scope.GLOBAL,
                    format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT)));
            return null;
        }

        return new ServicePaymentsData(orderServices);
    }
}
