package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsByExternalCodeFindQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import com.icicall.lukoil.superproject.domain.main.EntityCodeType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class LoadingActSearchStrategy implements EntitySearchStrategy<LoadingActDtoWrapper, TransshipmentActsWrapper> {
    ResourceBundle messagesBundle;
    TransshipmentActsByExternalCodeFindQuery transshipmentActsByExternalCodeFindQuery;

    @Override
    public TransshipmentActsWrapper findCorrespondingEntity(LoadingActDtoWrapper dto,
                                                            Status.Builder<TransshipmentActsWrapper> status) {
        TransshipmentActsWrapper entity = new TransshipmentActsWrapper(dto.isDeleted());

        Collection<TransshipmentAct> acts = new ArrayList<>(transshipmentActsByExternalCodeFindQuery.perform(
                dto.getLoadingAct().getExpenseInvoiceId().toString(),
                EntityCodeType.LTSM.name(),
                ActionType.DISPATCH,
                TransshipmentActCreator.INTEGRATION));

        dto.getActs()
                .keySet()
                .forEach(a -> {
                    List<TransshipmentAct> found = acts.stream()
                            .filter(act -> Objects.equals(act.getNumber(), a.number())
                                    && Objects.equals(act.getDate(), a.date())
                                    && Objects.equals(act.getCargoType().name(), a.getCargoType().name())
                                    && Objects.equals(act.getMaterial().getCode(), a.mtrCode()))
                            .toList();

                    if (found.size() > 1) {
                        status.addValidationError(LoadingActDto.Fields.positions,
                                format(messagesBundle.getString("tooManyDispatchActsFoundWithParams"),
                                        a.number(),
                                        a.date(),
                                        a.mtrCode()));
                        acts.removeAll(found);
                        return;
                    }

                    if (found.isEmpty()) {
                        log.info("No acts found with param: number - {}, date - {}", a.number(), a.date());
                    } else {
                        TransshipmentAct act = found.iterator().next();

                        entity.add(a, act);
                        acts.remove(act);
                    }
                });

        entity.addActsToDelete(acts);

        return entity;
    }
}
