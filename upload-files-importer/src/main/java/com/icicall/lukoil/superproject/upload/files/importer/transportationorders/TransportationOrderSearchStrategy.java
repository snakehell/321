package com.icicall.lukoil.superproject.upload.files.importer.transportationorders;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.ResourceBundle;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.UNKNOWN_OBJECT_CODE;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderSearchStrategy implements EntitySearchStrategy<OrderDto, TransportationOrder> {
    ResourceBundle filesImporterMessagesBundle;
    TransportationOrderService transportationOrderService;

    @Override
    public TransportationOrder findCorrespondingEntity(OrderDto dto, Status.Builder<TransportationOrder> status) {
        Optional<TransportationOrder> found =
                Optionals.firstNonEmpty(
                        () -> Optional.of(dto.getOrderId())
                                .map(ConversionUtils::convertToExistInteger)
                                .map(String::valueOf)
                                .flatMap(transportationOrderService::findByCode),
                        () -> transportationOrderService.findByNumber(dto.getOrderNumber()));

        if (found.isPresent()) {
            return found.get();
        }
        status.addValidationError(OrderDto.Fields.orderNumber,
                format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), dto.getOrderNumber()));
        return null;
    }
}
