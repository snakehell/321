package com.icicall.lukoil.superproject.web.dictionaries.routenodes;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RouteNodesManager implements Serializable {
    final RouteNodeService routeNodeService;
    final ResourceBundle messagesBundle;

    @Getter
    final Filters filters;

    @Getter
    List<RouteNodeDto> items = Collections.emptyList();

    public void update() {
        RouteNodeSearchCriteria searchCriteria = filters.toSearchCriteria();

        if (!StringUtils.hasText(searchCriteria.getNameOrKnoteTemplate())
                && !StringUtils.hasText(searchCriteria.getCode())) {
            ToastAssistant.showError(messagesBundle.getString("needAtLeastOneFieldForSearch"));
            return;
        }

        items = routeNodeService.getAll(filters.toSearchCriteria());
    }

    public RouteNodeDto get(@NonNull UUID id) {
        return routeNodeService.get(id);
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String nameOrKnoteTemplate;
        String code;

        public RouteNodeSearchCriteria toSearchCriteria() {
            return RouteNodeSearchCriteria.builder()
                    .nameOrKnoteTemplate(strip(nameOrKnoteTemplate))
                    .code(strip(code))
                    .build();
        }
    }
}
