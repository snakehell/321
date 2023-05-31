package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.cargotypes.CargoTypeService;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailablePlanBatchTypes {
    @Getter
    List<PlanBatchType> values;

    public AvailablePlanBatchTypes(User currentUser, CargoTypeService cargoTypeService) {
        values = cargoTypeService.getAvailableCargoTypes(currentUser.getUsername())
                .stream()
                .map(PlanBatchType::getByCargoType)
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toList());

        values.sort(Comparator.naturalOrder());
    }
}
