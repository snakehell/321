package com.icicall.lukoil.superproject.web.dictionaries.contracts;

import com.icicall.lukoil.superproject.application.contracts.ContractService;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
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
public class ContractsManager implements Serializable {

    final ContractService contractService;
    @Getter
    final Filters filters;

    @Getter
    List<ContractDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = contractService.getAll(filters.toSearchCriteria());
    }

    public ContractDto get(@NonNull UUID id) {
        return contractService.get(id);
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;

        public ContractSearchCriteria toSearchCriteria() {
            return ContractSearchCriteria.builder()
                    .numberTemplate(strip(template))
                    .build();
        }
    }
}
