package com.icicall.lukoil.superproject.integration.postingdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySaveStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.ResourceBundle;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostingDocumentSaveStrategy implements EntitySaveStrategy<TransshipmentActsWrapper> {
    TransshipmentActService service;
    ResourceBundle messagesBundle;

    @Override
    public Optional<TransshipmentActsWrapper> save(TransshipmentActsWrapper entity,
                                                   Status.Builder<TransshipmentActsWrapper> status) {
        entity.getTransshipmentActs()
                .forEach(service::save);
        return Optional.empty();
    }
}
