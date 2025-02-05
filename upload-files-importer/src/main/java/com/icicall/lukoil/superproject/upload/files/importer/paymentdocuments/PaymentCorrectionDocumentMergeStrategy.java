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
public class PaymentCorrectionDocumentMergeStrategy
        implements DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentCorrectionDocumentsData> {
    ResourceBundle filesImporterMessagesBundle;

    @Override
    public void merge(Collection<PaymentAssignmentDocumentDto> dto,
                      PaymentCorrectionDocumentsData entity,
                      UploadResult.Builder<PaymentCorrectionDocumentsData> status) {
        dto.forEach(paymentAssignmentDocumentDto -> {
            PaymentDocument paymentCorrectionDocument = entity.find(paymentAssignmentDocumentDto);
            map(paymentCorrectionDocument, paymentAssignmentDocumentDto, entity, status);
        });
    }

    private void map(PaymentDocument paymentCorrectionDocument,
                     PaymentAssignmentDocumentDto dto,
                     PaymentCorrectionDocumentsData entity,
                     UploadResult.Builder<PaymentCorrectionDocumentsData> status) {
        if (StringUtils.hasText(dto.getText())) {
            //TODO: refactor
            extractText("(РАСЧ.*СЧ[ЕЁ]Т:|ACCOUNT №)([\\d|\\s]+)", 2,
                    dto.getText(),
                    paymentCorrectionDocument::setBankAccount);
            extractText("(КОРР.*СЧ[ЕЁ]Т:)([\\d|\\s]+)", 2,
                    dto.getText(),
                    paymentCorrectionDocument::setCorrespondentAccount);
            extractText("БИК:([\\d|\\s].*)", 1,
                    dto.getText(),
                    paymentCorrectionDocument::setBic);
            extractText("З А Д А Н И Е(.*)Н А(.*)П Л А Т Е Ж(.*)/(\\S+)",
                    4,
                    dto.getText(),
                    paymentCorrectionDocument::setDocumentPostfix);

            UploadDocumentDto document = buildUploadDocument(dto.getText(),
                    buildFileName(paymentCorrectionDocument, paymentCorrectionDocument.getCreateDate()));
            entity.addUploadDocument(document);

            paymentCorrectionDocument.setDocumentHeaderId(document.getHeader().getId());

            dto.setText(ConversionUtils.cleanUp(dto.getText()));
        } else {
            paymentCorrectionDocument.setDocumentType(dto.getDocumentType());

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
                paymentCorrectionDocument.setCreateDate(createDate.get());
            }

            LocalDate modifiedDate = ConversionUtils.convertUploadedToDate(dto.getChangeDate());
            if (modifiedDate != null) {
                paymentCorrectionDocument.setModifiedDate(modifiedDate);
            }

            if (StringUtils.hasText(dto.getPaymentAssignmentCode())) {
                paymentCorrectionDocument.setPaymentCode(dto.getPaymentAssignmentCode().strip());
            }

            if (StringUtils.hasText(dto.getPaymentAssignmentNumber())) {
                paymentCorrectionDocument.setPaymentAssignmentNumber(dto.getPaymentAssignmentNumber().strip());
            }

            ConversionUtils.convertToInteger(dto.getPaymentAssignmentOrderNumber())
                    .ifPresent(paymentCorrectionDocument::setPaymentAssignmentOrderNumber);

            paymentCorrectionDocument.setDocumentField(dto.getDocumentField());
        }
    }

    private String buildFileName(PaymentDocument paymentCorrectionDocument, LocalDate paymentAssignmentDate) {
        val paymentAssignmentNumber = StringUtils.hasText(paymentCorrectionDocument.getPaymentAssignmentNumber())
                ? paymentCorrectionDocument.getPaymentAssignmentNumber()
                : paymentCorrectionDocument.getShippingDocument().getPaymentAssignmentNumber();

        return String.format("%s_%s_corr_%s.txt",
                paymentAssignmentNumber,
                paymentCorrectionDocument.getDocumentPostfix(),
                paymentAssignmentDate);
    }

    private UploadDocumentDto buildUploadDocument(String text, String fileName) {
        UploadDocumentDto uploadDocument = ConversionUtils.convertToUploadDocument(text);
        uploadDocument.getHeader().setFileName(fileName);

        return uploadDocument;
    }

    private void extractText(String pattern, int group, String text, Consumer<String> setter) {
        Optional.ofNullable(pattern)
                .map(p -> findInText(pattern, group, text))
                .map(String::strip)
                .map(StringUtils::trimAllWhitespace)
                .filter(StringUtils::hasText)
                .ifPresent(setter);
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
