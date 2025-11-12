package com.icicall.lukoil.superproject.web.components.salesplaces;

import com.icicall.ideal.portal.spring.web.layout.LocaleController;
import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class SalesPlaceChooserManager extends AbstractSalesPlaceChooserManager {

    public SalesPlaceChooserManager(SalesPlaceService service,
                                    ResourceBundle messagesBundle,
                                    ResourceBundle applicationBundle,
                                    LocaleController localeController) {
        super(service, messagesBundle, applicationBundle, localeController);
    }
}
