package com.icicall.lukoil.superproject.integration.routenodes;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodeImportConfig {
    Validator validator;
    RouteNodeSearchStrategy searchStrategy;
    RouteNodeMergeStrategy mergeStrategy;
    RouteNodeService service;

    @Bean
    public Config<RouteNodeDto, RouteNode> routeNodeImportConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                RouteNode::new,
                mergeStrategy,
                ((entity, status) -> Optional.of(service.save(entity))));
    }
}
