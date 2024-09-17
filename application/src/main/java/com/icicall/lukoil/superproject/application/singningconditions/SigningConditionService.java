package com.icicall.lukoil.superproject.application.singningconditions;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionReportDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionsSearchCriteria;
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
public class SigningConditionService {

    SigningConditions signingConditions;
    SigningConditionsReportQuery reportQuery;
    SigningConditionsMapper mapper;

    public List<SigningConditionReportDto> getReports(@NonNull SigningConditionsSearchCriteria searchCriteria) {
        return reportQuery.perform(searchCriteria);
    }

    public List<SigningConditionDto> getAll(@NonNull SigningConditionsSearchCriteria searchCriteria) {
        return signingConditions.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public SigningConditionDto get(@NonNull UUID id) {
        return mapper.mapToDto(signingConditions.get(id));
    }

    @Transactional
    public void remove(@NonNull UUID id) {
        signingConditions.remove(id);
    }

    @Transactional
    public RequestResult<SigningConditionDto> save(SigningConditionDto signingCondition) {
        String validationMessage = validate(signingCondition);

        if (!StringUtils.isBlank(validationMessage)) {
            return RequestResult.buildFailureRequestResult(signingCondition, validationMessage);
        }

        signingConditions.add(mapper.mapToEntity(signingCondition));

        return RequestResult.buildSuccessRequestResult(signingCondition);
    }

    private String validate(SigningConditionDto signingCondition) {
        if (signingConditions.isNameUsed(signingCondition.getId(), signingCondition.getName())) {
            return "recordNameAlreadyUsed";
        }

        return null;
    }
}
