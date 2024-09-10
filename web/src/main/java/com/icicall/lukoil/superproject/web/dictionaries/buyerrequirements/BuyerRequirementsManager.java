package com.icicall.lukoil.superproject.web.dictionaries.buyerrequirements;

import com.icicall.lukoil.superproject.application.buyerrequirements.BuyerRequirementService;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementReportDto;
import com.icicall.lukoil.superproject.common.web.buyerrequirements.BuyerRequirementSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuyerRequirementsManager implements Serializable {
    final BuyerRequirementService service;

    @Getter
    final Filters filters;

    @Getter
    List<BuyerRequirementReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = service.getReports(filters.toSearchCriteria());
    }

    public BuyerRequirementDto create() {
        return new BuyerRequirementDto();
    }

    public BuyerRequirementDto get(@NonNull UUID id) {
        return service.get(id);
    }

    public void remove(BuyerRequirementReportDto dto) {
        service.remove(dto.getId());
        update();
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String nameTemplate;
        String requirementTextTemplate;

        public BuyerRequirementSearchCriteria toSearchCriteria() {
            return BuyerRequirementSearchCriteria.builder()
                    .nameTemplate(strip(nameTemplate))
                    .requirementTextTemplate(strip(requirementTextTemplate))
                    .build();
        }
    }
}
