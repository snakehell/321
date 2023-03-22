package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.StTransshipmentActPosition;

import java.util.Collection;
import java.util.UUID;

public interface TransshipmentActs {

    Collection<StTransshipmentAct> get(Collection<UUID> ids);

    Collection<StTransshipmentActPosition> getPositions(Collection<UUID> ids);

    StTransshipmentActPosition getPosition(UUID id);

    StTransshipmentActPosition add(StTransshipmentActPosition position);
}
