package com.icicall.lukoil.superproject.upload.files.importer.routetelegrams;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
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
public class RouteTelegramDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<RouteTelegramDocumentDto>, RouteTelegramDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    TransportationOrderService transportationOrderService;

    @Override
    public RouteTelegramDocumentsData findCorrespondingEntity(Collection<RouteTelegramDocumentDto> dto,
                                                              Status.Builder<RouteTelegramDocumentsData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(RouteTelegramDocumentDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<TransportationOrder> found = orderId.flatMap(transportationOrderService::findByCode);

        if (found.isPresent()) {
            return new RouteTelegramDocumentsData(found.get());
        }

        status.addValidationError(RouteTelegramDocumentDto.Fields.orderId,
                format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.orElse(null)));
        return null;
    }
}
