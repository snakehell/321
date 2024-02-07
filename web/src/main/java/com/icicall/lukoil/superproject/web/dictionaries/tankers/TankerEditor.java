package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.idealfaces.components.EditorController;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerSubTypeDto;
import com.icicall.lukoil.superproject.common.tankertypes.TankerTypeDto;
import com.icicall.lukoil.superproject.web.tankers.TankerTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.List;

@ViewScoped
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankerEditor implements EditorController<TankerDto> {
    @Getter
    TankerDto tanker;
    @Getter
    List<TankerTypeDto> tankerTypesList;
    @Getter
    List<TankerSubTypeDto> tankerSubTypesList;
    @Getter
    List<TankerSubSubTypeDto> tankerSubSubTypesList;

    final TankerService service;

    final TankerTypes tankerTypes;

    @Override
    public void prepare(TankerDto tanker) {
        this.tanker = tanker;
        fillTankerTypes();
    }

    @Override
    public void save() {
        service.save(tanker);
    }

    private void fillTankerTypes() {
        tankerTypesList = tankerTypes.getTypes();
        tankerSubTypesList = tankerTypes.getSubTypesByType(tanker.getType());
        tankerSubSubTypesList = tankerTypes.getSubSubTypesByType(tanker.getType(), tanker.getSubType());
    }

    public void onTankerTypeChange() {
        tanker.setSubType(null);
        tankerSubTypesList = tankerTypes.getSubTypesByType(tanker.getType());

        onTankerSubTypeChange();
    }

    public void onTankerSubTypeChange() {
        tanker.setSubSubType(null);
        tankerSubSubTypesList = tankerTypes.getSubSubTypesByType(tanker.getType(), tanker.getSubType());

        if (tankerSubSubTypesList.size() == 1) {
            tanker.setSubSubType(tankerSubSubTypesList.get(0));
        }
    }

    public boolean isSubSubTypeFieldRequired() {
        return tanker != null && tanker.getType() != null
                && ((tanker.getSubType() == null && !tanker.getType().isSubSubTypeNullable())
                || (tanker.getSubType() != null && !tanker.getSubType().isSubSubTypeNullable()));
    }

    public boolean isSubTypeFieldRequired() {
        return tanker != null
                && tanker.getType() != null
                && !tanker.getType().isSubTypeNullable();
    }
}
