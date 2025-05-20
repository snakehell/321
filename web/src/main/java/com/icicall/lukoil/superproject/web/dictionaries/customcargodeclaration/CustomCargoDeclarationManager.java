package com.icicall.lukoil.superproject.web.dictionaries.customcargodeclaration;

import com.icicall.ideal.portal.spring.core.user.User;
import com.icicall.lukoil.superproject.application.customcargodeclarations.CustomCargoDeclarationService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import lombok.AccessLevel;
import lombok.Getter;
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
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.utils.StringUtils.strip;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CustomCargoDeclarationManager implements Serializable {
    final CustomCargoDeclarationService customCargoDeclarationService;
    @Getter
    final Filters filters;

    @Getter
    List<CustomCargoDeclarationDto> items = Collections.emptyList();

    @PostConstruct
    public void update() {
        items = customCargoDeclarationService.getAll(filters.toSearchCriteria());
    }

    public CustomCargoDeclarationDto get(@NonNull UUID id) {
        return customCargoDeclarationService.get(id);
    }

    @Component
    @ViewScoped
    @Getter
    @Setter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Filters implements Serializable {
        String template;

        final String username;

        public Filters(User currentUser) {
            this.username = currentUser.getUsername();
        }

        public CustomCargoDeclarationSearchCriteria toSearchCriteria() {
            return CustomCargoDeclarationSearchCriteria.builder()
                    .template(strip(template))
                    .username(username)
                    .restricted(true)
                    .build();
        }
    }
}
