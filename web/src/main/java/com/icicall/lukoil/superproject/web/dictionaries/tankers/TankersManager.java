package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankersManager implements Serializable {

    final TankerService tankerService;
    final IntegrationRequestService integrationRequestService;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    @Getter
    List<TankerDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = tankerService.getAll(filters.toSearchCriteria());
    }

    public TankerDto get(@NonNull Integer id) {
        return tankerService.get(id);
    }

    public TankerDto create() {
        return TankerDto.builder()
                .build();
    }

    public void export() {
        Collection<TankerDto> selectedTankers = items.stream()
                .filter(TankerDto::isSelected)
                .collect(Collectors.toList());
        if (selectedTankers.isEmpty()) {
            Toasts.showError(messagesBundle.getString("selectEntitiesToExport"));
            return;
        }

        final int maxEntitiesToExport = 300;
        if (selectedTankers.size() > 300) {
            Toasts.showError(format(messagesBundle.getString("exportEntitiesMoreThenMax"), maxEntitiesToExport));
            return;
        }

        integrationRequestService.post(DataFlow.TANKERS, selectedTankers);
        update();
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .template(template)
                    .build();
        }
    }
}
