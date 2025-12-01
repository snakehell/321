package com.icicall.lukoil.superproject.web.components.supplydirections;

import com.icicall.lukoil.superproject.application.supplydirections.SupplyDirectionService;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;


@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SupplyDirectionChooserManager {
    SupplyDirectionService service;
    ResourceBundle messagesBundle;

    public List<SupplyDirectionDto> search(SupplyDirectionSearchCriteria searchCriteria) {
        if (!StringUtils.hasText(searchCriteria.getNameTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())) {
            String message = messagesBundle.getString("needAtLeastThreeSymbolForSearch");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
            return new ArrayList<>();
        }

        return service.getAll(searchCriteria);
    }
}
