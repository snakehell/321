package com.icicall.lukoil.superproject.web.components.counterparties;

import com.icicall.lukoil.superproject.application.counterparties.CounterpartyService;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class CounterpartyChooserManager extends AbstractCounterpartyChooserManager {

    public CounterpartyChooserManager(CounterpartyService service,
                                      ResourceBundle messagesBundle,
                                      ResourceBundle applicationBundle) {
        super(service, messagesBundle, applicationBundle);
    }

    public String getDisplayName(CounterpartyDto counterparty, String nameTemplate, boolean activeNameSign) {
        return buildDisplayName(counterparty, nameTemplate, activeNameSign);
    }
}
