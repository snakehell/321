package com.icicall.lukoil.superproject.web.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.LoadingInstructionDocumentTypeService;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionDocumentTypeDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LoadingInstructionDocumentTypes {
    List<LoadingInstructionDocumentTypeDto> loadingInstructionDocumentTypeDtos;

    public LoadingInstructionDocumentTypes(LoadingInstructionDocumentTypeService service) {
        this.loadingInstructionDocumentTypeDtos = service.getAll();
    }

    public List<LoadingInstructionDocumentTypeDto> getAll() {
        return Collections.unmodifiableList(loadingInstructionDocumentTypeDtos);
    }

    public List<LoadingInstructionDocumentTypeDto> getAll(boolean binding, boolean activity) {
        return loadingInstructionDocumentTypeDtos.stream()
            .filter(p -> p.isBinding() == binding && p.isActivity() == activity)
            .collect(Collectors.toUnmodifiableList());
    }
}
