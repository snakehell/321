package com.icicall.lukoil.superproject.integration.transshipmentactsadditionalinfo;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.AdditionalDocumentType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.exporter.ConvertEntityToRequestDtoStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;

import javax.validation.constraints.NotNull;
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
                        d.getStampDate()))
                .collect(Collectors.toList()));

        return dto;
    }

    private String getAdditionalDocumentTypeCode(@NotNull AdditionalDocumentType additionalDocumentType) {
        switch (additionalDocumentType) {
            case LOADING_ORDER:             return "01";
            case RU_INSPECTORATE_REPORT:    return "02";
            case QUALITY_CERTIFICATE:       return "03";
            case CARGO_MANIFEST_STAMP_DATE: return "04";
            default:    throw new IllegalArgumentException("Unexpected enum constant: " + additionalDocumentType);
        }
    }
}
