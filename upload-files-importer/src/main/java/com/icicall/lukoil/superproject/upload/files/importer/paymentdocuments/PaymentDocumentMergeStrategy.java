package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
            map(paymentDocument, paymentAssignmentDocumentDto, entity, status);
        });
    }

    private void map(PaymentDocument paymentDocument,
                     PaymentAssignmentDocumentDto dto,
                     PaymentDocumentsData entity,
                     Builder<PaymentDocumentsData> status) {
        if (StringUtils.hasText(dto.getText())) {
            //TODO: refactor
            extractText("(РАСЧ.*СЧ[ЕЁ]Т:|ACCOUNT №)([\\d|\\s]+)", 2, dto.getText(), paymentDocument::setBankAccount);
            extractText("(КОРР.*СЧ[ЕЁ]Т:)([\\d|\\s]+)", 2, dto.getText(), paymentDocument::setCorrespondentAccount);
            extractText("БИК:([\\d|\\s].*)", 1, dto.getText(), paymentDocument::setBic);
            extractText("З А Д А Н И Е(.*)Н А(.*)П Л А Т Е Ж(.*)/(\\S+)",
                    4,
                    dto.getText(),
                    paymentDocument::setDocumentPostfix);

            UploadDocumentDto document = buildUploadDocument(dto.getText(), buildFileName(paymentDocument));
            entity.addUploadDocument(document);

            paymentDocument.setDocumentHeaderId(document.getHeader().getId());

            dto.setText(ConversionUtils.cleanUp(dto.getText()));
        } else {
            paymentDocument.setDocumentType(dto.getDocumentType());

            ConversionUtils.convertToLocalDate(dto.getCreateDate(), dateFormatter)
                    .ifPresent(paymentDocument::setCreateDate);

            ConversionUtils.convertToLocalDate(dto.getChangeDate(), dateFormatter)
                    .ifPresent(paymentDocument::setModifiedDate);

            if (StringUtils.hasText(dto.getPaymentAssignmentCode())) {
                paymentDocument.setPaymentCode(dto.getPaymentAssignmentCode().strip());
            }

            if (StringUtils.hasText(dto.getPaymentAssignmentNumber())) {
                paymentDocument.setPaymentAssignmentNumber(dto.getPaymentAssignmentNumber().strip());
            }

            ConversionUtils.convertToInteger(dto.getPaymentAssignmentOrderNumber())
                    .ifPresent(paymentDocument::setPaymentAssignmentOrderNumber);

            paymentDocument.setDocumentField(dto.getDocumentField());
        }
    }

    private String buildFileName(PaymentDocument paymentDocument) {
        val paymentAssignmentNumber = StringUtils.hasText(paymentDocument.getPaymentAssignmentNumber())
                ? paymentDocument.getPaymentAssignmentNumber()
                : paymentDocument.getShippingDocument().getPaymentAssignmentNumber();

        return String.format("%s_%s.txt", paymentAssignmentNumber, paymentDocument.getDocumentPostfix());
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }

    private void extractText(String pattern, int group, String text, Consumer<String> setter) {
        String found = Optional.ofNullable(pattern)
                .map(p -> findInText(pattern, group, text))
                .map(String::trim)
                .map(StringUtils::trimAllWhitespace)
                .filter(StringUtils::hasText)
                .orElse(null);
        setter.accept(found);
    }

    private String findInText(String pattern, int group, String text) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(text);
        if (m.find()) {
            return m.group(group);
        }
        return null;
    }
}
