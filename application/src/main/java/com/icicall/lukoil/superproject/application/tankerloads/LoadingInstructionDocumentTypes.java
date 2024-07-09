package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tankerloads.LoadingInstructionDocumentType;
import lombok.NonNull;

import java.util.List;
import java.util.UUID;

public interface LoadingInstructionDocumentTypes {
    List<LoadingInstructionDocumentType> getAll();

    List<LoadingInstructionDocumentTypeDto> getReports(LoadingInstructionDocumentTypeSearchCriteria searchCriteria);

    LoadingInstructionDocumentType get(UUID id);

    void remove(@NonNull UUID id);

    LoadingInstructionDocumentType add(LoadingInstructionDocumentType loadingInstructionDocumentType);

    boolean nameAlreadyUsed(LoadingInstructionDocumentTypeDto loadingInstructionDocumentTypeDto);
}
