package com.icicall.lukoil.superproject.integration.requests;

import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestStatus;
import com.icicall.lukoil.superproject.integration.exporter.EntityValidationStrategy;
import com.icicall.lukoil.superproject.integration.exporter.ExportResult;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.function.Function;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class EntityValidationStrategyCollectionWrapper<E, T> implements EntityValidationStrategy<E> {
    IntegrationRequestService integrationRequestService;
    Function<E, Collection<T>> entityCollectionMapper;
    EntityValidationStrategy<T> wrappedExportStrategy;
    Function<T, IntegrationRequestStatus> integrationRequestStatusProducer;

    @Override
    public void validate(E entity, ExportResult.Builder exportResult) {
        entityCollectionMapper.apply(entity)
                .forEach(e -> {
                    ExportResult.Builder<T> singleEntityExportResult = ExportResult.builder(e);
                    wrappedExportStrategy.validate(e, singleEntityExportResult);
                    if (singleEntityExportResult.hasErrors()) {
                        String message = singleEntityExportResult.build().getMessage();
                        IntegrationRequestStatus integrationRequestStatus = integrationRequestStatusProducer.apply(e);
                        integrationRequestStatus.setStatus(IntegrationRequestStatus.Status.NOT_VALID_TO_TRANSFER);
                        integrationRequestStatus.setMessage(message);
                        integrationRequestService.save(integrationRequestStatus);

                        exportResult.addError(message);
                    }
                });
    }
}
