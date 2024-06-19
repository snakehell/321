package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypeService;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionDocumentTypes {
    List<LoadingInstructionDocumentTypeDto> loadingInstructionDocumentTypeDtos;

    public LoadingInstructionDocumentTypes(LoadingInstructionDocumentTypeService service) {
        this.loadingInstructionDocumentTypeDtos = service.getReports(
                new LoadingInstructionDocumentTypeSearchCriteria(null));
    }

    public List<LoadingInstructionDocumentTypeDto> getDtos() {
        return loadingInstructionDocumentTypeDtos;
    }

    public List<LoadingInstructionDocumentTypeDto> getDtosByParameters(boolean binding, boolean visible) {
        return loadingInstructionDocumentTypeDtos.stream()
                .filter(p -> p.isBinding() == binding && p.isVisible() == visible)
                .collect(Collectors.toList());
    }
}
