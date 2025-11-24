package com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsExistedFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria.PositionFilter;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria.TransshipmentPointFilter;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.text.MessageFormat.format;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class LoadingActSearchStrategy implements EntitySearchStrategy<ActDataWrapper, TransshipmentActsWrapper> {
    TransshipmentActsExistedFindQuery transshipmentActsExistedFindQuery;
    TransshipmentActs transshipmentActs;
    ResourceBundle messagesBundle;
    Collection<TransshipmentAct> acts;

    @Override
    public TransshipmentActsWrapper findCorrespondingEntity(ActDataWrapper dto,
                                                            Status.Builder<TransshipmentActsWrapper> status) {
        TransshipmentActsWrapper entity = new TransshipmentActsWrapper(dto.deleted());
        ActData actData = dto.actData();

        List<TransshipmentAct> found = acts.stream()
                .filter(act -> Objects.equals(act.getNumber(), actData.number())
                        && Objects.equals(act.getDate(), actData.date())
                        && Objects.equals(act.getCargoType().name(), actData.getCargoType().name())
                        && Objects.equals(act.getMaterial().getCode(), actData.mtrCode()))
                .toList();

        if (found.size() > 1) {
            status.addValidationError(LoadingActDto.Fields.positions,
                    format(messagesBundle.getString("tooManyDispatchActsFoundWithParams"),
                            actData.number(),
                            actData.date(),
                            actData.mtrCode()));
            acts.removeAll(found);
        } else if (found.isEmpty()) {
            log.info("No integration acts found with param: number - {}, date - {}", actData.number(), actData.date());

            val transshipmentPointIds = dto.transshipmentPoint() == null
                    ? List.<UUID>of()
                    : List.of(dto.transshipmentPoint().getId());

            TransshipmentPointFilter transshipmentPointFilter = new TransshipmentPointFilter(
                    transshipmentPointIds, dto.transportHub().getId());
            Collection<PositionFilter> positionsFilter = dto.positions()
                    .stream()
                    .flatMap(p -> p.getExpenses().stream())
                    .flatMap(e -> e.getAcceptances().stream())
                    .map(a -> {
                        String tankerImo = StringUtils.strip(a.getAcceptanceTankerImo());
                        String vehicleNumber = tankerImo != null
                                ? null
                                : a.getAcceptanceTransportNumber();
                        return new PositionFilter(a.getAcceptanceDocumentDate(), null, vehicleNumber, tankerImo);
                    })
                    .collect(Collectors.toSet());

            boolean createdByUserExists = transshipmentActsExistedFindQuery.perform(
                    TransshipmentActExistedSearchCriteria.builder()
                            .number(actData.number())
                            .date(actData.date())
                            .creator(TransshipmentActCreator.USER)
                            .actionType(ActionType.DISPATCH)
                            .cargoType(actData.getCargoType())
                            .materialCode(actData.mtrCode())
                            .documentValue(actData.documentValue())
                            .transshipmentPointFilter(transshipmentPointFilter)
                            .positionsFilter(positionsFilter)
                            .build());
            if (createdByUserExists) {
                status.addValidationError(LoadingActDto.Fields.positions,
                        format(messagesBundle.getString("transshipmentActAlreadyCreatedByUser"),
                                actData.number(),
                                actData.date(),
                                actData.mtrCode()));
            }
        } else {
            TransshipmentAct act = found.iterator().next();

            entity.add(actData, transshipmentActs.get(act.getId()));
            acts.remove(act);
        }

        return entity;
    }
}
