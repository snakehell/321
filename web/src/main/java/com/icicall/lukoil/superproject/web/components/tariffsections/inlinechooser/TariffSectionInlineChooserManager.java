package com.icicall.lukoil.superproject.web.components.tariffsections.inlinechooser;

import com.icicall.lukoil.superproject.application.tariffsections.TariffSectionService;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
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
public class TariffSectionInlineChooserManager {

    TariffSectionService service;

    public List<TariffSectionDto> search(TariffSectionSearchCriteria searchCriteria) {
        return service.getForChooser(searchCriteria);
    }
}
