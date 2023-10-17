package com.icicall.lukoil.superproject.upload.files.importer.paymentdocuments;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status.Builder;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentHeaderDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentState;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentDocument;
import com.icicall.lukoil.superproject.upload.files.importer.utils.ConversionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentDocumentMergeStrategy
        implements DtoMergeStrategy<Collection<PaymentAssignmentDocumentDto>, PaymentDocumentsData> {
    ApplicationEventPublisher publisher;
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
        if (StringUtils.hasText(dto.getText())) {
            //TODO: refactor
            extractText("(РАСЧ.*СЧ[ЕЁ]Т:|ACCOUNT №)([\\d|\\s]+)", 2, dto.getText(), paymentDocument::setBankAccount);
            extractText("(КОРР.*СЧ[ЕЁ]Т:)([\\d|\\s]+)", 2, dto.getText(), paymentDocument::setCorrespondentAccount);
            extractText("БИК:([\\d|\\s].*)", 1, dto.getText(), paymentDocument::setBic);
            extractText("З А Д А Н И Е(.*)Н А(.*)П Л А Т Е Ж(.*)/([\\w].*) ОТ",
                    4,
                    dto.getText(),
                    paymentDocument::setDocumentPostfix);

            UploadDocumentDto document = buildUploadDocument(dto.getText().getBytes(StandardCharsets.UTF_8),
                    buildFileName(paymentDocument));
            paymentDocument.setDocumentHeaderId(document.getHeader().getId());

            publisher.publishEvent(new SaveUploadedFileEvent(document));
        } else {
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

    private String buildFileName(PaymentDocument paymentDocument) {
        return String.format("%s_%s.txt",
                paymentDocument.getPaymentAssignmentNumber(),
                paymentDocument.getDocumentPostfix());
    }

    private UploadDocumentDto buildUploadDocument(byte[] content, String fileName) {
        UploadDocumentHeaderDto uploadDocumentHeaderDto = UploadDocumentHeaderDto.builder()
                .id(UUID.randomUUID())
                .fileName(fileName)
                .contentType("text/plain")
                .state(UploadDocumentState.CREATED)
                .build();

        return UploadDocumentDto.builder()
                .header(uploadDocumentHeaderDto)
                .content(content)
                .build();
    }

    private void extractText(String pattern, int group, String text, Consumer<String> setter) {
        Optional.ofNullable(pattern)
                .map(p -> findInText(pattern, group, text))
                .map(String::trim)
                .map(StringUtils::trimAllWhitespace)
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
