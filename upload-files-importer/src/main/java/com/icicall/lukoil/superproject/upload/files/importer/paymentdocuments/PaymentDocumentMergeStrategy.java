package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.common.uploads.filescontent.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Collection;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentDocumentMergeStrategy
        implements DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> {
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    @Override
    public void merge(Collection<PaymentAssignmentDocumentDto> dto,
                      PaymentDocumentsData entity,
                      Builder<PaymentDocumentsData> status) {
        dto.forEach(paymentAssignmentDocumentDto -> {
            PaymentDocument paymentDocument = entity.find(paymentAssignmentDocumentDto);
            map(paymentDocument, paymentAssignmentDocumentDto, status);
        });
    }

    private void map(PaymentDocument paymentDocument,
                     PaymentAssignmentDocumentDto dto,
                     Builder<PaymentDocumentsData> status) {
        paymentDocument.setDocumentType(dto.getDocumentType());

        ConversionUtils.convertToInteger(dto.getDocumentTypeId())
                .ifPresent(paymentDocument::setDocumentTypeId);

        ConversionUtils.convertToLocalDate(dto.getCreateDate(), dateFormatter)
                .ifPresent(paymentDocument::setCreateDate);

        ConversionUtils.convertToLocalDate(dto.getChangeDate(), dateFormatter)
                .ifPresent(paymentDocument::setModifiedDate);

        paymentDocument.setPaymentCode(dto.getPaymentAssignmentCode());
        paymentDocument.setPaymentAssignmentNumber(dto.getPaymentAssignmentNumber());

        ConversionUtils.convertToInteger(dto.getPaymentAssignmentOrderNumber())
                .ifPresent(paymentDocument::setPaymentAssignmentOrderNumber);

        paymentDocument.setDocumentField(dto.getDocumentField());
    }
}
