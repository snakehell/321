package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActPosition;

import java.util.Collection;
import java.util.UUID;

public interface TransshipmentActs {

    Collection<TransshipmentAct> get(Collection<UUID> ids);

    Collection<TransshipmentActPosition> getPositions(Collection<UUID> ids);

    TransshipmentActPosition getPosition(UUID id);

    TransshipmentActPosition add(TransshipmentActPosition position);
}
