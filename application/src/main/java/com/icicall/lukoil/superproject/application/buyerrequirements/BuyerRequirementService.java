package com.icicall.lukoil.superproject.application.buyerrequirements;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementReportDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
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
public class BuyerRequirementService {
    BuyerRequirements buyerRequirements;
    BuyerRequirementReportQuery buyerRequirementReportQuery;
    BuyerRequirementMapper mapper;

    public List<BuyerRequirementDto> getAll(@NonNull BuyerRequirementSearchCriteria searchCriteria) {
        return buyerRequirements.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<BuyerRequirementReportDto> getReports(@NonNull BuyerRequirementSearchCriteria searchCriteria) {
        return buyerRequirementReportQuery.perform(searchCriteria);
    }

    public BuyerRequirementDto get(@NonNull UUID id) {
        return mapper.mapToDto(buyerRequirements.get(id));
    }

    @Transactional
    public void remove(@NonNull UUID id) {
        buyerRequirements.remove(id);
    }

    @Transactional
    public RequestResult<BuyerRequirementDto> save(BuyerRequirementDto buyerRequirement) {
        if (buyerRequirements.isNameUsed(buyerRequirement.getId(), buyerRequirement.getName())) {
            return RequestResult.buildFailureRequestResult(buyerRequirement, "recordNameAlreadyUsed");
        }

        buyerRequirements.add(mapper.mapToEntity(buyerRequirement));

        return RequestResult.buildSuccessRequestResult(buyerRequirement);
    }
}
