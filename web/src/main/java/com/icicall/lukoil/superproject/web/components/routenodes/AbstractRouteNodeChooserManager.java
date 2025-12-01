package com.icicall.lukoil.superproject.web.components.routenodes;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.omnifaces.util.Messages;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractRouteNodeChooserManager {

    RouteNodeService routeNodeService;
    ResourceBundle applicationBundle;
    ResourceBundle messagesBundle;

    public List<RouteNodeDto> search(RouteNodeSearchCriteria searchCriteria) {
        if (StringUtils.isBlank(searchCriteria.getNameOrKnoteTemplate())
                && StringUtils.isBlank(searchCriteria.getCode())
                && searchCriteria.getCounterpartyLinkSearchCondition() == null
                && searchCriteria.getTransportationType() == null
                && searchCriteria.getCargoType() == null) {

            String message = messagesBundle.getString("needAtLeastThreeSymbolForSearch");
            ToastAssistant.showError(message);
            Messages.addGlobalError(message);
            return new ArrayList<>();
        }

        return routeNodeService.getAll(searchCriteria)
                .stream()
                .sorted(Comparator.comparing(RouteNodeDto::getKnote, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /**
     * Формирует строку с КССС кодом и кодом узла (при наличии).
     */
    public String buildDetailsInfo(RouteNodeDto routeNode) {
        String delimiter = ": ";
        String code = formatDetailPart(delimiter, applicationBundle.getString("ksssCode"), routeNode.getCode());
        String knote = formatDetailPart(delimiter, applicationBundle.getString("routeCode"), routeNode.getKnote());

        return StringUtils.join(COMMA, List.of(code, knote));
    }

    private String formatDetailPart(String delimiter, String key, String value) {
        if (StringUtils.isBlank(value)) {
            return "";
        }

        return key + delimiter + value;
    }
}
