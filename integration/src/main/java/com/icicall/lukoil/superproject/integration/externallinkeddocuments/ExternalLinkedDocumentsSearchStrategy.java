package com.icicall.lukoil.superproject.integration.externallinkeddocuments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.externallinkeddocuments.ExternalLinkedDocumentHeadersService;
import com.icicall.lukoil.superproject.domain.main.externallinkeddocuments.ExternalLinkedDocumentHeader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExternalLinkedDocumentsSearchStrategy  implements
        EntitySearchStrategy<ExternalLinkedDocumentsHeaderDto, ExternalLinkedDocumentHeader> {

    ExternalLinkedDocumentHeadersService service;

    @Override
    public ExternalLinkedDocumentHeader findCorrespondingEntity(ExternalLinkedDocumentsHeaderDto dto,
                                                                Status.Builder<ExternalLinkedDocumentHeader> status) {
        return service.find(dto.getDocumentTypePrev(), dto.getDocumentIdPrev())
                .orElse(null);
    }
}
