package com.icicall.lukoil.superproject.web.components.buyerrequirements;

import com.icicall.lukoil.superproject.application.buyerrequirements.BuyerRequirementService;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_SEPARATOR;
import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuyerRequirementChooserManager {
    BuyerRequirementService service;

    public List<BuyerRequirementDto> search(BuyerRequirementSearchCriteria searchCriteria) {
        return service.getAll(searchCriteria)
                .stream()
                .sorted(Comparator.comparing(BuyerRequirementDto::getName))
                .collect(Collectors.toList());
    }

    public String getRequirementText(BuyerRequirementDto buyerRequirementDto) {
        return buyerRequirementDto.getRequirementText()
                .replaceAll(LINE_SEPARATOR + "+", SEMICOLON);
    }
}
