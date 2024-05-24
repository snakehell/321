package com.icicall.lukoil.superproject.web.components.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyChooserManager {
    CounterpartyService service;
    ResourceBundle messagesBundle;

    public List<CounterpartyDto> search(CounterpartySearchCriteria searchCriteria) {
        if (!StringUtils.hasText(searchCriteria.getNameTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())
                && CollectionUtils.isEmpty(searchCriteria.getRoles())) {
            ToastAssistant.showError(messagesBundle.getString("needAtLeastThreeSymbolForSearch"));
            return new ArrayList<>();
        }
        return service.getAll(searchCriteria);
    }

    public String getFormatValue(CounterpartyDto counterparty) {
        if (counterparty.getEnglishName() == null || counterparty.getEnglishName().isBlank()) {
            return counterparty.getName();
        }

        return counterparty.getEnglishName();
    }
}
