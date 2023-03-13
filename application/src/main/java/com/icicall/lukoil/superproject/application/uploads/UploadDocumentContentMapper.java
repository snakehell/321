package com.icicall.lukoil.superproject.application.uploads;

import com.icicall.lukoil.superproject.common.uploads.filescontent.ServicePaymentDto;
import com.icicall.lukoil.superproject.common.uploads.filescontent.UploadDocumentContentDto;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.uploads.filescontent.UploadDocumentContent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

@Mapper(subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public abstract class UploadDocumentContentMapper {

    @Mapping(target = "processingStatus", source = "processingStatus.status")
    @SubclassMapping(source = ServicePayment.class, target = ServicePaymentDto.class)
    abstract UploadDocumentContentDto mapToDto(UploadDocumentContent entity);

    @SubclassMapping(source = ServicePaymentDto.class, target = ServicePayment.class)
    abstract UploadDocumentContent mapToEntity(UploadDocumentContentDto dto);
}
