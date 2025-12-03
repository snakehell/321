package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.Config;
import com.icicall.ideal.integrator.importer.impl.DtoValidation;
import com.icicall.lukoil.superproject.application.Entities;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoContent;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransportEventDatesIntegrationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArrivalInfoImportConfig {
    Validator validator;
    ArrivalInfoSearchStrategy searchStrategy;
    ArrivalInfoMergeStrategy mergeStrategy;
    Entities entities;
    TransportEventDatesIntegrationService transportEventDatesIntegrationService;

    @Bean
    public Config<ArrivalInfoDto, Collection<ArrivalInfoContent>> arrivalInfoImporterConfiguration() {
        return new Config<>(DtoValidation.jsr303(validator),
                searchStrategy,
                () -> null,
                mergeStrategy,
                ((entity, status) -> {
                    entities.save(entity.stream()
                            .map(ArrivalInfoContent::getObject)
                            .toList());

                    entity.stream()
                            .collect(Collectors.groupingBy(ArrivalInfoContent::getTransportEventDatesRelation,
                                    Collectors.mapping(ArrivalInfoContent::getExportEntityId,
                                            Collectors.filtering(Objects::nonNull, Collectors.toList()))))
                            .forEach((k, v) ->
                                    transportEventDatesIntegrationService.exportTransportEventDates(v, k));
                    return Optional.of(entity);
                }));
    }
}
