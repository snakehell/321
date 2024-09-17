package com.icicall.lukoil.superproject.web.materialtechnicalresources;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeService;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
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
public class AvailablePlanningMaterialTechnicalResourcesNodes {
    List<MaterialTechnicalResourceNodeDto> values;

    public AvailablePlanningMaterialTechnicalResourcesNodes(MaterialTechnicalResourceNodeService service,
                                                            User currentUser) {
        values = service.getAvailableForPlanning(currentUser.getUsername());
    }

    public List<MaterialTechnicalResourceNodeDto> getValues() {
        return Collections.unmodifiableList(values);
    }

    public List<MaterialTechnicalResourceNodeDto> getValuesByCargoType(CargoType cargoType) {
        return getValuesByCargoType(List.of(cargoType));
    }

    public List<MaterialTechnicalResourceNodeDto> getValuesByCargoType(List<CargoType> cargoTypes) {
        if (cargoTypes == null || cargoTypes.isEmpty()) {
            return Collections.emptyList();
        }

        return values.stream()
                .filter(mtr -> cargoTypes.contains(mtr.getCargoType()))
                .collect(Collectors.toUnmodifiableList());
    }

    public boolean isMtrAvailable(MaterialTechnicalResourceNodeDto mtr) {
        return values.contains(mtr);
    }
}
