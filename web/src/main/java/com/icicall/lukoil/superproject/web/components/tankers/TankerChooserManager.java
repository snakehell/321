package com.icicall.lukoil.superproject.web.components.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class TankerChooserManager extends AbstractTankerChooserManager {
    public TankerChooserManager(ResourceBundle applicationBundle,
                                TankerService service,
                                ResourceBundle messagesBundle) {
        super(applicationBundle, service, messagesBundle);
    }

    public String getDisplayName(TankerDto tanker) {
        return buildDisplayName(tanker, nameTemplate);
    }
}
