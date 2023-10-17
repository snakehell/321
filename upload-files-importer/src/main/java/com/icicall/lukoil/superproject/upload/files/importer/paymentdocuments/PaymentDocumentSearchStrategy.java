package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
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
public class PaymentDocumentSearchStrategy implements
        EntitySearchStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;
    TransportationOrderService transportationOrderService;

    @Override
    public PaymentDocumentsData findCorrespondingEntity(Collection<PaymentAssignmentDocumentDto> dto,
                                                        Status.Builder<PaymentDocumentsData> status) {
        Optional<String> orderId = dto.stream()
                .findFirst()
                .map(PaymentAssignmentDocumentDto::getOrderId)
                .map(ConversionUtils::convertToExistInteger)
                .map(String::valueOf);

        Optional<TransportationOrder> found = orderId.flatMap(transportationOrderService::findByCode);

        if (found.isPresent()) {
            return new PaymentDocumentsData(found.get());
        }

        status.addValidationError(PaymentAssignmentDocumentDto.Fields.orderId,
                format(filesImporterMessagesBundle.getString(UNKNOWN_OBJECT_CODE), orderId.orElse(null)));
        return null;
    }
}
