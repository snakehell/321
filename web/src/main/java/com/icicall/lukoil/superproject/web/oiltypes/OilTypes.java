package com.icicall.lukoil.superproject.web.oiltypes;

import com.icicall.lukoil.superproject.application.oiltypes.OilTypeService;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilTypes {
    List<OilTypeDto> values;

    public OilTypes(OilTypeService service) {
        this.values = service.getAll(OilTypeSearchCriteria.builder().build());
    }

    public List<OilTypeDto> getValues() {
        return Collections.unmodifiableList(values);
    }
}
