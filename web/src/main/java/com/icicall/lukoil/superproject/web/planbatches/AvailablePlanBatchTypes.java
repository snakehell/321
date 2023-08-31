package com.icicall.lukoil.superproject.web.planbatches;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.planbatchtypes.PlanBatchTypeService;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AvailablePlanBatchTypes {
    List<PlanBatchType> values;

    public AvailablePlanBatchTypes(User currentUser, PlanBatchTypeService planBatchTypeService) {
        values = planBatchTypeService.getAvailablePlanBatchTypes(currentUser.getUsername())
                .stream()
                .distinct()
                .collect(Collectors.toList());

        values.sort(Comparator.naturalOrder());
    }

    public List<PlanBatchType> getValues() {
        return Collections.unmodifiableList(values);
    }
}
