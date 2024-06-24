package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.OrderRemovalDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramCorrectionDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.RouteTelegramReconciliationDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.tn.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.transshipment.TransshipmentActUploadDto;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnOrder;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnOrderRemovalDocument;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnPaymentAssignmentDocument;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnRouteTelegramCorrectionDocument;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnRouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnRouteTelegramReceipt;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnRouteTelegramReconciliation;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnService;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnServicePayment;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnTariffCatalogItem;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.tn.TnTariffSection;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.transshipment.TransshipmentActUpload;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static com.icicall.lukoil.superproject.application.uploads.UploadDocumentContentMapper.MethodNames.CONVERT_TO_INSTANT;

@Mapper(subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public abstract class UploadDocumentContentMapper {

    @Mapping(target = "processingStatus", source = "processingStatus.status")
    @Mapping(target = "fileName", source = "uploadDocumentEvent.fileName")
    @Mapping(target = "uploadDocumentHeaderId", source = "uploadDocumentEvent.uploadDocumentHeaderId")
    @SubclassMapping(source = TnServicePayment.class, target = ServicePaymentDto.class)
    @SubclassMapping(source = TnOrder.class, target = OrderDto.class)
    @SubclassMapping(source = TnPaymentAssignmentDocument.class, target = PaymentAssignmentDocumentDto.class)
    @SubclassMapping(source = TnRouteTelegramDocument.class, target = RouteTelegramDocumentDto.class)
    @SubclassMapping(source = TnRouteTelegramCorrectionDocument.class,
            target = RouteTelegramCorrectionDocumentDto.class)
    @SubclassMapping(source = TnOrderRemovalDocument.class, target = OrderRemovalDocumentDto.class)
    @SubclassMapping(source = TnService.class, target = ServiceDto.class)
    @SubclassMapping(source = TnTariffCatalogItem.class, target = TariffCatalogItemDto.class)
    @SubclassMapping(source = TnTariffSection.class, target = TariffSectionDto.class)
    @SubclassMapping(source = TnRouteTelegramReceipt.class, target = RouteTelegramReceiptDto.class)
    @SubclassMapping(source = TnRouteTelegramReconciliation.class, target = RouteTelegramReconciliationDto.class)
    @SubclassMapping(source = TransshipmentActUpload.class, target = TransshipmentActUploadDto.class)
    public abstract UploadDocumentContentDto mapToDto(UploadDocumentContent entity);

    @Mapping(target = "processingStatus.status", source = "processingStatus")
    @Mapping(target = "processingStatus.timestamp",
            source = "processingTimestamp",
            qualifiedByName = CONVERT_TO_INSTANT)
    @Mapping(target = "processingStatus.description", source = "processingDescription")
    @SubclassMapping(source = ServicePaymentDto.class, target = TnServicePayment.class)
    @SubclassMapping(source = OrderDto.class, target = TnOrder.class)
    @SubclassMapping(source = PaymentAssignmentDocumentDto.class, target = TnPaymentAssignmentDocument.class)
    @SubclassMapping(source = RouteTelegramDocumentDto.class, target = TnRouteTelegramDocument.class)
    @SubclassMapping(source = RouteTelegramCorrectionDocumentDto.class,
            target = TnRouteTelegramCorrectionDocument.class)
    @SubclassMapping(source = OrderRemovalDocumentDto.class, target = TnOrderRemovalDocument.class)
    @SubclassMapping(source = ServiceDto.class, target = TnService.class)
    @SubclassMapping(source = TariffCatalogItemDto.class, target = TnTariffCatalogItem.class)
    @SubclassMapping(source = TariffSectionDto.class, target = TnTariffSection.class)
    @SubclassMapping(source = RouteTelegramReceiptDto.class, target = TnRouteTelegramReceipt.class)
    @SubclassMapping(source = RouteTelegramReconciliationDto.class, target = TnRouteTelegramReconciliation.class)
    @SubclassMapping(source = TransshipmentActUploadDto.class, target = TransshipmentActUpload.class)
    public abstract UploadDocumentContent mapToEntity(UploadDocumentContentDto dto);

    @Named(CONVERT_TO_INSTANT)
    Instant convertToInstant(LocalDateTime localDateTime) {
        if (localDateTime != null) {
            return Instant.from(localDateTime.atZone(ZoneId.systemDefault()));
        }
        return null;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String CONVERT_TO_INSTANT = "convertToInstant";
    }
}
