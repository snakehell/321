package com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestBody;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class ConvertTransshipmentActToTransshipmentActAdditionalInfoStrategy implements
        ConvertEntityToRequestDtoStrategy<TransshipmentAct, TransshipmentActAdditionalInfo> {
    @Override
    public TransshipmentActAdditionalInfo convert(TransshipmentAct entity, ExportResult.Builder exportResult) {
        TransshipmentActAdditionalInfo dto = new TransshipmentActAdditionalInfo();

        dto.setActId(entity.getId());
        dto.setDocuments(entity.getAdditionalDocuments()
                .stream()
                .map(d -> new Document(getAdditionalDocumentTypeCode(d.getType()),
                        d.getNumber(),
                        d.getDate(),
                        d.getStampDate(),
                        d.getOriginalsNumber()))
                .collect(Collectors.toList()));

        return dto;
    }

    @Override
    public Collection<IntegrationRequestBody> convert(TransshipmentAct entity,
                                                      TransshipmentActAdditionalInfo requestDto,
                                                      ObjectMapper objectMapper) throws JsonProcessingException {
        IntegrationRequestBody integrationRequestBody = new IntegrationRequestBody();
        integrationRequestBody.setEntityId(entity.getId().toString());
        integrationRequestBody.setEntityIntegrationVersion(entity.getAdditionalDocumentsVersion());
        integrationRequestBody.setSerializedBody(objectMapper.writeValueAsString(requestDto));

        return List.of(integrationRequestBody);
    }

    private String getAdditionalDocumentTypeCode(@NotNull AdditionalDocumentType additionalDocumentType) {
        switch (additionalDocumentType) {
            case LOADING_ORDER:             return "01";
            case RU_INSPECTORATE_REPORT:    return "02";
            case QUALITY_CERTIFICATE:       return "03";
            case CARGO_MANIFEST_STAMP_DATE: return "04";
            case CERTIFICATE_OF_ORIGIN:     return "05";
            default:    throw new IllegalArgumentException("Unexpected enum constant: " + additionalDocumentType);
        }
    }
}
