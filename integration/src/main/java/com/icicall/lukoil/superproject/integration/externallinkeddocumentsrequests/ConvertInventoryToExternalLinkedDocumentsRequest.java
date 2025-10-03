package com.icicall.lukoil.superproject.integration.externallinkeddocumentsrequests;

import com.icicall.lukoil.superproject.application.externallinkeddocumenttypes.ExternalLinkedDocumentTypesService;
import com.icicall.lukoil.superproject.domain.main.inventories.Inventory;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.NoSuchElementException;

import static com.icicall.lukoil.superproject.domain.main.requests.DataFlow.INVENTORY_EXTERNAL_LINKED_DOCUMENTS_REQUEST;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertInventoryToExternalLinkedDocumentsRequest implements ConvertEntityToRequestDtoStrategy
        <Collection<Inventory>, Collection<ExternalLinkedDocumentsRequestDto>> {

    ExternalLinkedDocumentTypesService externalLinkedDocumentTypesService;

    @Override
    public Collection<ExternalLinkedDocumentsRequestDto> convert(Collection<Inventory> entities,
                                                                 ExportResult.Builder exportResult) {
        String searchKeyword = INVENTORY_EXTERNAL_LINKED_DOCUMENTS_REQUEST.name();
        String type = externalLinkedDocumentTypesService.findDocumentCode(searchKeyword)
                .orElseThrow(() -> new NoSuchElementException("Code not found by search key word: " + searchKeyword));

        return entities.stream()
                .map(inventory -> {
                    ExternalLinkedDocumentsRequestDto exportDto = new ExternalLinkedDocumentsRequestDto();
                    exportDto.setId(inventory.getId().toString());
                    exportDto.setType(type);
                    return exportDto;
                })
                .toList();
    }
}
