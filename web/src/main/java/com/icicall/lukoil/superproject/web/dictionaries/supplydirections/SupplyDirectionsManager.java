package com.icicall.lukoil.superproject.web.dictionaries.supplydirections;

import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SupplyDirectionsManager implements Serializable {
    final SupplyDirectionService supplyDirectionService;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<SupplyDirectionDto> items = Collections.emptyList();

    public void update() {
        SupplyDirectionSearchCriteria searchCriteria = filters.toSearchCriteria();

        if (!StringUtils.hasText(searchCriteria.getNameTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())) {
            ToastAssistant.showError(messagesBundle.getString("needAtLeastOneFieldForSearch"));
            return;
        }

        items = supplyDirectionService.getAll(filters.toSearchCriteria());
    }

    public SupplyDirectionDto get(@NonNull UUID id) {
        return supplyDirectionService.get(id);
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        String code;

        public SupplyDirectionSearchCriteria toSearchCriteria() {
            return SupplyDirectionSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .code(strip(code))
                    .build();
        }
    }
}
