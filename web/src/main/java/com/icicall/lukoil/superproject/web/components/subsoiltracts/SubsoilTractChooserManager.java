package com.icicall.lukoil.superproject.web.components.subsoiltracts;

import com.icicall.lukoil.superproject.application.subsoiltracts.SubsoilTractService;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractSearchCriteria;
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
public class SubsoilTractChooserManager {
    SubsoilTractService service;

    public List<SubsoilTractDto> search(SubsoilTractSearchCriteria searchCriteria) {
        return service.getAll(searchCriteria);
    }
}
