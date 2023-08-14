package com.icicall.lukoil.superproject.web.components.routenodes;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
public class RouteNodeChooserManager {
    RouteNodeService routeNodeService;
    ResourceBundle messagesBundle;

    public List<RouteNodeDto> search(RouteNodeSearchCriteria searchCriteria) {
        if (!StringUtils.hasText(searchCriteria.getNameOrKnoteTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())
                && searchCriteria.getCounterpartyLinkSearchCondition() == null) {

            Toasts.showError(messagesBundle.getString("needAtLeastOneSymbolForSearch"));
            return new ArrayList<>();
        }

        return routeNodeService.getAll(searchCriteria);
    }
}
