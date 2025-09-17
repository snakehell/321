package com.icicall.lukoil.superproject.web.components.routenodes.multichooser;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.web.components.routenodes.AbstractRouteNodeChooserManager;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.util.ResourceBundle;

@Component
@ViewScoped
public class RouteNodeMultiChooserManager extends AbstractRouteNodeChooserManager {

    public RouteNodeMultiChooserManager(RouteNodeService routeNodeService,
                                        ResourceBundle applicationBundle,
                                        ResourceBundle messagesBundle) {
        super(routeNodeService, applicationBundle, messagesBundle);
    }

    /**
     * Отображает наименование транспортного узла в списке "Выбрано" и "Доступно для выбора".
     */
    public String getDisplayName(RouteNodeDto routeNode) {
        if (routeNode == null) {
            return "";
        }

        return String.format("%s (%s)", routeNode.getName(), buildDetailsInfo(routeNode));
    }
}
