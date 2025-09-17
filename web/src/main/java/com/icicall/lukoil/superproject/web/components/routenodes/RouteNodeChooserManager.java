package com.icicall.lukoil.superproject.web.components.routenodes;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class RouteNodeChooserManager extends AbstractRouteNodeChooserManager {

    public RouteNodeChooserManager(RouteNodeService routeNodeService,
                                   ResourceBundle applicationBundle,
                                   ResourceBundle messagesBundle) {
        super(routeNodeService, applicationBundle, messagesBundle);
    }
}
