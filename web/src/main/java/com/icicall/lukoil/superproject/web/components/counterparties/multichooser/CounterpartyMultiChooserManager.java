package com.icicall.lukoil.superproject.web.components.counterparties.multichooser;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.web.components.counterparties.AbstractCounterpartyChooserManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CounterpartyMultiChooserManager extends AbstractCounterpartyChooserManager {
    String nameTemplate;
    boolean activeNameSign = true;

    public CounterpartyMultiChooserManager(CounterpartyService service,
                                           ResourceBundle messagesBundle,
                                           ResourceBundle applicationBundle) {
        super(service, messagesBundle, applicationBundle);
    }

    @Override
    protected void onSearchFailure(CounterpartySearchCriteria searchCriteria) {
        nameTemplate = searchCriteria.getNameTemplate();
        activeNameSign = searchCriteria.isSearchByActiveName();
    }

    @Override
    protected void onSearchSuccessful(CounterpartySearchCriteria searchCriteria) {
        nameTemplate = searchCriteria.getNameTemplate();
        activeNameSign = searchCriteria.isSearchByActiveName();
    }

    /**
     * Отображает наименование контрагента в списке "Выбрано".
     */
    public String getDisplayName(CounterpartyDto counterparty) {
        return buildDisplayName(counterparty);
    }

    /**
     * Отображает наименование контрагента в списке "Доступно для выбора".
     */
    public String getAvailableItemDisplayName(CounterpartyDto counterparty) {
        return buildDisplayName(counterparty, nameTemplate, activeNameSign);
    }
}
