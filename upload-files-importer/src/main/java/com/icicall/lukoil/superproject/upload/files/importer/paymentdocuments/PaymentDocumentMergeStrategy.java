package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.PaymentDocument;
import com.icicall.lukoil.superproject.upload.files.importer.impl.DtoMergeStrategy;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.icicall.lukoil.superproject.upload.files.importer.MessageKeys.MISSING_REQUIRED_FIELD;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentDocumentMergeStrategy
        implements DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;

    @Override
    public void merge(Collection<PaymentAssignmentDocumentDto> dto,
                      PaymentDocumentsData entity,
                      UploadResult.Builder<PaymentDocumentsData> status) {
        dto.forEach(paymentAssignmentDocumentDto -> {
            PaymentDocument paymentDocument = entity.find(paymentAssignmentDocumentDto);
            map(paymentDocument, paymentAssignmentDocumentDto, entity, status);
        });
    }

    private void map(PaymentDocument paymentDocument,
                     PaymentAssignmentDocumentDto dto,
                     PaymentDocumentsData entity,
                     UploadResult.Builder<PaymentDocumentsData> status) {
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

            Optional<LocalDate> createDate = Optional.of(dto)
                    .map(PaymentAssignmentDocumentDto::getCreateDate)
                    .map(ConversionUtils::convertUploadedToDate);

            if (createDate.isEmpty()) {
                status.addError(UploadResult.Category.MISSING_REQUIRED_FIELDS,
                        PaymentAssignmentDocumentDto.Fields.createDate,
                        null,
                        format(filesImporterMessagesBundle.getString(MISSING_REQUIRED_FIELD),
                                PaymentAssignmentDocumentDto.Fields.createDate));
            } else {
                entity.setPaymentAssignmentDate(createDate.get());
                paymentDocument.setCreateDate(createDate.get());
            }

            LocalDate modifiedDate = ConversionUtils.convertUploadedToDate(dto.getChangeDate());
            if (modifiedDate != null) {
                paymentDocument.setModifiedDate(modifiedDate);
            }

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
                .map(String::strip)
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
