package com.icicall.lukoil.superproject.web.dictionaries.unloadpoints;

import com.icicall.lukoil.superproject.application.common.RequestResult;
import com.icicall.lukoil.superproject.application.unloadpoints.UnloadPointService;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointReportDto;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointSearchCriteria;
import com.icicall.lukoil.superproject.web.utils.ToastAssistant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.faces.view.ViewScoped;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static com.icicall.lukoil.superproject.web.utils.Constants.LINE_BREAK;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UnloadPointsManager {

    final ResourceBundle messagesBundle;
    final UnloadPointService unloadPointService;
    @Getter
    final Filters filters;

    @Getter
    List<UnloadPointReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = unloadPointService.getReports(filters.toSearchCriteria());
    }

    public UnloadPointDto create() {
        return UnloadPointDto.builder()
                .id(UUID.randomUUID())
                .active(true)
                .build();
    }

    public UnloadPointDto get(@NonNull UUID id) {
        return unloadPointService.get(id);
    }

    public void remove(UnloadPointReportDto unloadPoint) {
        RequestResult<UnloadPointDto> result = unloadPointService.remove(unloadPoint.getId());
        update();

        if (result.isFailure()) {
            val messages = Objects.requireNonNullElse(result.getMessages(), List.<String>of())
                    .stream()
                    .filter(StringUtils::hasText)
                    .collect(Collectors.joining(LINE_BREAK));
            ToastAssistant.showError(messagesBundle.getString(messages));
        }
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;
        boolean onlyActive;

        public UnloadPointSearchCriteria toSearchCriteria() {
            return UnloadPointSearchCriteria.builder()
                    .nameTemplate(strip(template))
                    .onlyActive(onlyActive)
                    .build();
        }
    }
}
