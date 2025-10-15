package com.icicall.lukoil.superproject.web.components.salesplaces;

import com.icicall.lukoil.superproject.application.salesplaces.SalesPlaceService;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class SalesPlaceChooserManager extends AbstractSalesPlaceChooserManager {

    public SalesPlaceChooserManager(SalesPlaceService service,
                                    ResourceBundle messagesBundle,
                                    ResourceBundle applicationBundle) {
        super(service, messagesBundle, applicationBundle);
    }
}
