package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;
import lombok.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface TransshipmentActs {

    Collection<StTransshipmentAct> get(Collection<UUID> ids);

    TransshipmentAct get(UUID id);

    Collection<StTransshipmentActPosition> getPositions(Collection<UUID> ids);

    StTransshipmentActPosition getPosition(UUID id);

    StTransshipmentActPosition add(StTransshipmentActPosition position);

    TransshipmentAct add(TransshipmentAct transshipmentAct);

    Collection<TransshipmentAct> getActs(@NonNull TransshipmentActSearchCriteria searchCriteria);
}
