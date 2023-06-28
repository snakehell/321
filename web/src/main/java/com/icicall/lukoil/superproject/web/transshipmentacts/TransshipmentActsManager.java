package com.icicall.lukoil.superproject.web.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.StTransshipmentActService;
import com.icicall.lukoil.superproject.common.web.cargomovement.Operation;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActDto;
import com.icicall.lukoil.superproject.common.web.transshipmentacts.TransshipmentActPositionDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransshipmentActsManager implements Serializable {

    final StTransshipmentActService stTransshipmentActService;
    @Getter
    final Filters filters;

    @Getter
    List<TransshipmentActPositionDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = stTransshipmentActService.getAll(filters.toSearchCriteria());
    }

    public void exportActs() {
        Collection<UUID> actIds = items.stream()
                .map(TransshipmentActPositionDto::getAct)
                .filter(TransshipmentActDto::isChosen)
                .map(TransshipmentActDto::getId)
                .distinct()
                .collect(Collectors.toList());

        Collection<UUID> positionIds = items.stream()
                .filter(TransshipmentActPositionDto::isChosen)
                .map(TransshipmentActPositionDto::getId)
                .distinct()
                .collect(Collectors.toList());

        stTransshipmentActService.exportActs(actIds, positionIds);

        items.forEach(p -> {
            p.setChosen(false);
            p.getAct().setChosen(false);
        });
    }

    @Component
    @ViewScoped
    @NoArgsConstructor
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        Operation operation;
        String template;

        public SearchCriteria toSearchCriteria() {
            return SearchCriteria.builder()
                    .template(template)
                    .operation(operation)
                    .build();
        }
    }
}
