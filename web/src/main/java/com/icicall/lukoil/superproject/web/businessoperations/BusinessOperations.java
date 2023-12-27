package com.icicall.lukoil.superproject.web.businessoperations;

import com.icicall.lukoil.superproject.application.businessoperations.BusinessOperationService;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationDto;
import com.icicall.lukoil.superproject.common.web.businessoperations.BusinessOperationSearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BusinessOperations {
    final List<BusinessOperationDto> allValues;

    public BusinessOperations(BusinessOperationService service) {
        this.allValues = service.getAll(BusinessOperationSearchCriteria.builder().build());
        this.allValues.sort(Comparator.comparing(BusinessOperationDto::getCode));
    }

    public List<BusinessOperationDto> getAllValues() {
        return Collections.unmodifiableList(allValues);
    }

    public List<BusinessOperationDto> getValuesFilteredByPlanBatchType(PlanBatchType planBatchType) {
        return allValues.stream()
                .filter(t -> (t.getPlanBatchType()).equals(planBatchType))
                .collect(Collectors.toUnmodifiableList());
    }

    public Optional<BusinessOperationDto> findByCode(@NonNull String code) {
        return allValues.stream()
                .filter(o -> Objects.equals(o.getCode(), code))
                .findFirst();
    }

    public BusinessOperationDto getByCode(@NonNull String code) {
        return findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Unknown business operation code " + code));
    }
}
