package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.application.tankers.TankerService;
import com.icicall.lukoil.superproject.common.tankers.TankerDto;
import com.icicall.lukoil.superproject.common.tankers.TankerReportDto;
import com.icicall.lukoil.superproject.common.tankers.TankerSearchCriteria;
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

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;
import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankersManager implements Serializable {

    final TankerService tankerService;
    final ResourceBundle messagesBundle;
    @Getter
    final Filters filters;

    @Getter
    List<TankerReportDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = tankerService.getReport(filters.toSearchCriteria());
    }

    public TankerDto get(@NonNull Integer id) {
        return tankerService.get(id);
    }

    public TankerDto create() {
        return TankerDto.builder()
                .build();
    }

    public void export() {
        Collection<TankerReportDto> selectedTankers = items.stream()
                .filter(TankerReportDto::isSelected)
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

        var exportableTankers = selectedTankers.stream()
                .map(TankerReportDto::toExportEntity)
                .collect(Collectors.toList());

        tankerService.export(exportableTankers);
        update();
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String name;
        String imo;
        String mmsi;
        boolean searchByActiveName = true;

        public TankerSearchCriteria toSearchCriteria() {
            return TankerSearchCriteria.builder()
                    .name(strip(name))
                    .imo(strip(imo))
                    .mmsi(strip(mmsi))
                    .searchByActiveName(searchByActiveName)
                    .build();
        }
    }
}
