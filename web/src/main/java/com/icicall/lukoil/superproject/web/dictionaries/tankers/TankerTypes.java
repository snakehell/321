package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.lukoil.superproject.application.tankertypes.TankerTypeService;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerTypes {
    List<TankerTypeDto> allTypes;

    public TankerTypes(TankerTypeService service) {
        this.allTypes = service.getAll();
    }

    public List<TankerTypeDto> getTypes() {
        return Collections.unmodifiableList(allTypes);
    }

    public List<TankerSubTypeDto> getSubTypesByType(TankerTypeDto type) {
        if (type != null) {
            return Collections.unmodifiableList(type.getSubTypes());
        }

        return Collections.emptyList();
    }

    public List<TankerSubSubTypeDto> getSubSubTypesByType(TankerTypeDto type, TankerSubTypeDto subType) {
        if (subType != null) {
            return Collections.unmodifiableList(subType.getSubSubTypes());
        } else if (type != null) {
            return Collections.unmodifiableList(type.getSubSubTypes());
        } else {
            return Collections.emptyList();
        }
    }
}
