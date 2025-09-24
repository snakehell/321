package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.ResourceBundle;

import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PostingDocumentSearchStrategy
        implements EntitySearchStrategy<PostingDocumentDtoWrapper, TransshipmentActsWrapper> {
    ResourceBundle messagesBundle;
    TransshipmentActs transshipmentActs;

    @Override
    public TransshipmentActsWrapper findCorrespondingEntity(PostingDocumentDtoWrapper dto,
                                                            Status.Builder<TransshipmentActsWrapper> status) {
        TransshipmentActsWrapper entity = new TransshipmentActsWrapper(dto.isDeleted());

        dto.getActs()
                .keySet()
                .forEach(a -> {
                    TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                            .actDate(a.date())
                            .number(a.number())
                            .actionType(ActionType.RECEIPT)
                            .creator(TransshipmentActCreator.INTEGRATION)
                            .cargoType(a.getCargoType())
                            .onlyActive(true)
                            .build();
                    Collection<TransshipmentAct> found = transshipmentActs.getActs(searchCriteria);

                    if (found.size() > 1) {
                        status.addValidationError(PostingDocumentDto.Fields.acceptances,
                                format(messagesBundle.getString("tooManyReceiptActsFoundWithParams"),
                                        a.number(),
                                        a.date()));
                        return;
                    }

                    if (found.isEmpty()) {
                        log.info("No acts found with param: number - {}, date - {}", a.number(), a.date());
                        return;
                    }

                    TransshipmentAct act = found.iterator().next();

                    entity.add(a, act);
                });

        return entity;
    }
}
