package com.icicall.lukoil.superproject.web.components.routenodes;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;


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
                && searchCriteria.getCounterpartyLinkSearchCondition() == null
                && searchCriteria.getTransportationType() == null
                && searchCriteria.getCargoType() == null) {

            ToastAssistant.showError(messagesBundle.getString("needAtLeastOneSymbolForSearch"));
            return new ArrayList<>();
        }

        return routeNodeService.getAll(searchCriteria)
                .stream()
                .sorted(Comparator.comparing(RouteNodeDto::getKnote, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }
}
