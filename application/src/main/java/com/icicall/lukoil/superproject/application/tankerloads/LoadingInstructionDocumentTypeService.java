package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionDocumentTypeService {
    LoadingInstructionDocumentTypes loadingInstructionDocumentTypes;
    LoadingInstructionDocumentTypeMapper mapper;

    public List<LoadingInstructionDocumentTypeDto> getAll() {
        return loadingInstructionDocumentTypes.getAll()
            .stream()
            .map(mapper::mapToDto)
            .collect(Collectors.toList());
    }

    public List<LoadingInstructionDocumentTypeDto> getReports(
            LoadingInstructionDocumentTypeSearchCriteria loadingInstructionDocumentTypeSearchCriteria) {
        return loadingInstructionDocumentTypes.getReports(loadingInstructionDocumentTypeSearchCriteria);
    }

    public LoadingInstructionDocumentTypeDto get(UUID id) {
        return mapper.mapToDto(loadingInstructionDocumentTypes.get(id));
    }

    @Transactional
    public void remove(UUID id) {
        loadingInstructionDocumentTypes.remove(id);
    }

    @Transactional
    public RequestResult<LoadingInstructionDocumentTypeDto> save(LoadingInstructionDocumentTypeDto dto) {
        if (loadingInstructionDocumentTypes.nameAlreadyUsed(dto)) {
            return RequestResult.buildFailureRequestResult(dto, "documentNameAlreadyUsed");
        }

        loadingInstructionDocumentTypes.add(mapper.mapToEntity(dto));

        return RequestResult.buildSuccessRequestResult(dto);
    }
}
