package com.icicall.lukoil.superproject.web.uoms;

import com.icicall.lukoil.superproject.application.uoms.UomService;
import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.common.web.uoms.UomSearchCriteria;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Uoms {
    List<UomDto> values;

    public Uoms(UomService service) {
        this.values = service.getAll(UomSearchCriteria.builder().build());
    }

    public List<UomDto> getValues() {
        return Collections.unmodifiableList(values);
    }
}
