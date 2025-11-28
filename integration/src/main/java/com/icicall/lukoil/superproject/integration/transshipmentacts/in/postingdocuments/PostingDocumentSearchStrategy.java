package com.icicall.lukoil.superproject.integration.transshipmentacts.in.postingdocuments;

import com.icicall.ideal.integrator.importer.api.EntitySearchStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActs;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActsExistedFindQuery;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria.PositionFilter;
import com.icicall.lukoil.superproject.common.integration.transshipmentacts.TransshipmentActExistedSearchCriteria.TransshipmentPointFilter;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.ActData;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.TransshipmentActsWrapper;
import com.icicall.lukoil.superproject.integration.transshipmentacts.in.loadingacts.LoadingActDto;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.domain.main.EntityCodeType.LTSM;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PostingDocumentSearchStrategy implements EntitySearchStrategy<ActDataWrapper, TransshipmentActsWrapper> {
    TransshipmentActsExistedFindQuery transshipmentActsExistedFindQuery;
    TransshipmentActs transshipmentActs;
    ResourceBundle messagesBundle;
    Collection<TransshipmentAct> acts;

    @Override
    public TransshipmentActsWrapper findCorrespondingEntity(ActDataWrapper dto,
                                                            Status.Builder<TransshipmentActsWrapper> status) {
        TransshipmentActsWrapper entity = new TransshipmentActsWrapper(dto.isDeleted());
        ActData actData = dto.actData();

        Collection<TransshipmentAct> found = acts.stream()
                .filter(act -> Objects.equals(act.getNumber(), actData.number())
                        && Objects.equals(act.getDate(), actData.date())
                        && Objects.equals(act.getCargoType().name(), actData.getCargoType().name())
                        && Objects.equals(act.getMaterial().getCode(), actData.mtrCode()))
                .toList();

        if (found.isEmpty()) {
            TransshipmentActSearchCriteria searchCriteria = TransshipmentActSearchCriteria.builder()
                    .actDate(actData.date())
                    .number(actData.number())
                    .actionType(ActionType.RECEIPT)
                    .creator(TransshipmentActCreator.INTEGRATION)
                    .cargoType(actData.getCargoType())
                    .onlyActive(true)
                    .build();
            found = new ArrayList<>(transshipmentActs.getActs(searchCriteria));
            //TODO: get rid
            found.removeIf(act -> act.getPositions()
                    .stream()
                    .anyMatch(p -> !p.isDeleted() && p.findCode(LTSM).isPresent()));
        }

        if (found.size() > 1) {
            status.addValidationError(PostingDocumentDto.Fields.acceptances,
                    format(messagesBundle.getString("tooManyReceiptActsFoundWithParams"),
                            actData.number(),
                            actData.date(),
                            actData.mtrCode()));
            acts.removeAll(found);
        } else if (found.isEmpty()) {
            log.info("No integration acts found with param: number - {}, date - {}", actData.number(), actData.date());

            val transshipmentPointIds = dto.getTransshipmentPoint() == null
                    ? List.<UUID>of()
                    : List.of(dto.getTransshipmentPoint().getId());
            TransshipmentPointFilter transshipmentPointFilter = new TransshipmentPointFilter(
                    transshipmentPointIds, dto.getTransportHub().getId());

            boolean water = dto.isWater();
            Collection<PositionFilter> positionsFilter = dto.positions()
                    .stream()
                    .map(a -> {
                        String tankerImo;
                        String vehicleNumber;
                        if (water) {
                            tankerImo = StringUtils.strip(a.getAcceptanceTankerImo());
                            vehicleNumber = null;
                        } else {
                            tankerImo = null;
                            vehicleNumber = a.getAcceptanceTransportNumber();
                        }
                        return new PositionFilter(
                                a.getIncomingInvoiceDate(), a.getIncomingInvoiceNumber(), vehicleNumber, tankerImo);
                    })
                    .collect(Collectors.toSet());

            boolean createdByUserExists = transshipmentActsExistedFindQuery.perform(
                    TransshipmentActExistedSearchCriteria.builder()
                            .number(actData.number())
                            .date(actData.date())
                            .creator(TransshipmentActCreator.USER)
                            .actionType(ActionType.RECEIPT)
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
