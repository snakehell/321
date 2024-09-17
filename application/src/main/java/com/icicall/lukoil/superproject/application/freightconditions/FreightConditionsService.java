package com.icicall.lukoil.superproject.application.freightconditions;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionReportDto;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightConditionsService {

    FreightConditions freightConditions;
    FreightConditionReportQuery reportQuery;
    FreightConditionsMapper mapper;

    public List<FreightConditionReportDto> getReports(@NonNull FreightConditionsSearchCriteria searchCriteria) {
        return reportQuery.perform(searchCriteria);
    }

    public List<FreightConditionDto> getAll(@NonNull FreightConditionsSearchCriteria searchCriteria) {
        return freightConditions.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public FreightConditionDto get(@NonNull UUID id) {
        return mapper.mapToDto(freightConditions.get(id));
    }

    @Transactional
    public void remove(@NonNull UUID id) {
        freightConditions.remove(id);
    }

    @Transactional
    public RequestResult<FreightConditionDto> save(FreightConditionDto freightCondition) {
        String validationMessage = validate(freightCondition);

        if (!StringUtils.isBlank(validationMessage)) {
            return RequestResult.buildFailureRequestResult(freightCondition, validationMessage);
        }

        freightConditions.add(mapper.mapToEntity(freightCondition));

        return RequestResult.buildSuccessRequestResult(freightCondition);
    }

    private String validate(FreightConditionDto freightCondition) {
        if (freightConditions.isNameUsed(freightCondition.getId(), freightCondition.getName())) {
            return "recordNameAlreadyUsed";
        }

        return null;
    }
}
