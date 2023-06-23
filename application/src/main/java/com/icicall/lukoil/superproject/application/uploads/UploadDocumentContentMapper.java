package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.OrderDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.PaymentAssignmentDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.RouteTelegramDocumentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.RouteTelegramReceiptDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.ServiceDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.TariffCatalogItemDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.TariffSectionDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnOrder;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnPaymentAssignmentDocument;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnRouteTelegramDocument;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnRouteTelegramReceipt;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnService;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnServicePayment;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnTariffCatalogItem;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.TnTariffSection;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

@Mapper(subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public abstract class UploadDocumentContentMapper {

    @Mapping(target = "processingStatus", source = "processingStatus.status")
    @SubclassMapping(source = TnServicePayment.class, target = ServicePaymentDto.class)
    @SubclassMapping(source = TnOrder.class, target = OrderDto.class)
    @SubclassMapping(source = TnPaymentAssignmentDocument.class, target = PaymentAssignmentDocumentDto.class)
    @SubclassMapping(source = TnRouteTelegramDocument.class, target = RouteTelegramDocumentDto.class)
    @SubclassMapping(source = TnService.class, target = ServiceDto.class)
    @SubclassMapping(source = TnTariffCatalogItem.class, target = TariffCatalogItemDto.class)
    @SubclassMapping(source = TnTariffSection.class, target = TariffSectionDto.class)
    @SubclassMapping(source = TnRouteTelegramReceipt.class, target = RouteTelegramReceiptDto.class)
    public abstract UploadDocumentContentDto mapToDto(UploadDocumentContent entity);

    @SubclassMapping(source = ServicePaymentDto.class, target = TnServicePayment.class)
    @SubclassMapping(source = OrderDto.class, target = TnOrder.class)
    @SubclassMapping(source = PaymentAssignmentDocumentDto.class, target = TnPaymentAssignmentDocument.class)
    @SubclassMapping(source = RouteTelegramDocumentDto.class, target = TnRouteTelegramDocument.class)
    @SubclassMapping(source = ServiceDto.class, target = TnService.class)
    @SubclassMapping(source = TariffCatalogItemDto.class, target = TnTariffCatalogItem.class)
    @SubclassMapping(source = TariffSectionDto.class, target = TnTariffSection.class)
    @SubclassMapping(source = RouteTelegramReceiptDto.class, target = TnRouteTelegramReceipt.class)
    public abstract UploadDocumentContent mapToEntity(UploadDocumentContentDto dto);
}
