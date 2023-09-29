package com.icicall.lukoil.superproject.web.components.unloadpoints;

import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UnloadPointChooserManager {
    UnloadPointService service;

    public List<UnloadPointDto> search(UnloadPointSearchCriteria searchCriteria) {
        return service.getAll(searchCriteria);
    }
}
