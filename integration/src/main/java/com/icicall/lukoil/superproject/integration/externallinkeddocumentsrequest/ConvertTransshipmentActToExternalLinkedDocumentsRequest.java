package com.icicall.lukoil.superproject.integration.externallinkeddocumentsrequest;

import com.icicall.lukoil.superproject.application.externallinkeddocumenttypes.ExternalLinkedDocumentTypesService;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.Operation;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.EnumMap;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConvertTransshipmentActToExternalLinkedDocumentsRequest implements ConvertEntityToRequestDtoStrategy
        <Collection<TransshipmentAct>, Collection<ExternalLinkedDocumentsRequestDto>> {

    ExternalLinkedDocumentTypesService externalLinkedDocumentTypesService;

    @Override
    public Collection<ExternalLinkedDocumentsRequestDto> convert(Collection<TransshipmentAct> entities,
                                                                 ExportResult.Builder exportResult) {
        EnumMap<Operation, String> typesCodes = new EnumMap<>(Operation.class);

        return entities.stream()
                .map(act -> {
                    ExternalLinkedDocumentsRequestDto exportDto = new ExternalLinkedDocumentsRequestDto();
                    exportDto.setId(act.getId().toString());
                    exportDto.setType(resolveType(act, typesCodes));
                    return exportDto;
                })
                .collect(Collectors.toList());
    }

    private String resolveType(@NonNull TransshipmentAct act, EnumMap<Operation, String> typesCodes) {
        Operation operation = act.getOperation();

        return typesCodes.computeIfAbsent(operation, p -> {
            String operationName = operation.name();

            return externalLinkedDocumentTypesService.findIntegrationCodeBy(operationName)
                    .orElseThrow(() -> new NoSuchElementException("Code not found by operation: " + operationName));
        });
    }
}
