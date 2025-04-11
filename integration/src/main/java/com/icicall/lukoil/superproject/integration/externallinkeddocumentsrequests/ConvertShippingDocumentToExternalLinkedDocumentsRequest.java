package com.icicall.lukoil.superproject.integration.externallinkeddocumentsrequests;

import com.icicall.lukoil.superproject.application.externallinkeddocumenttypes.ExternalLinkedDocumentTypesService;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.domain.main.requests.DataFlow.FREIGHT_COSTS_EXTERNAL_LINKED_DOCUMENTS_REQUEST;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertShippingDocumentToExternalLinkedDocumentsRequest implements ConvertEntityToRequestDtoStrategy
        <Collection<ShippingDocument>, Collection<ExternalLinkedDocumentsRequestDto>> {

    ExternalLinkedDocumentTypesService externalLinkedDocumentTypesService;

    @Override
    public Collection<ExternalLinkedDocumentsRequestDto> convert(Collection<ShippingDocument> entities,
                                                                 ExportResult.Builder exportResult) {
        String searchKeyword = FREIGHT_COSTS_EXTERNAL_LINKED_DOCUMENTS_REQUEST.name();

        String type = externalLinkedDocumentTypesService.findDocumentCode(searchKeyword)
                .orElseThrow(() -> new NoSuchElementException("Code not found by search key word: " + searchKeyword));

        return convertPositionsIds(entities, type);
    }

    private List<ExternalLinkedDocumentsRequestDto> convertPositionsIds(Collection<ShippingDocument> shippingDocuments,
                                                                        String type) {
        return shippingDocuments.stream()
                .flatMap(s -> s.getServices().stream())
                .flatMap(s -> s.getPayments().stream())
                .filter(p -> !p.isDeleted())
                .map(ServicePayment::getId)
                .filter(Objects::nonNull)
                .map(UUID::toString)
                .map(positionId -> {
                    ExternalLinkedDocumentsRequestDto exportDto = new ExternalLinkedDocumentsRequestDto();
                    exportDto.setId(positionId);
                    exportDto.setType(type);
                    return exportDto;
                })
                .collect(Collectors.toList());
    }
}
