package com.icicall.lukoil.superproject.web.dictionaries.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankerService;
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
import java.util.Collections;
import java.util.List;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TankersManager implements Serializable {

    final TankerService tankerService;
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
