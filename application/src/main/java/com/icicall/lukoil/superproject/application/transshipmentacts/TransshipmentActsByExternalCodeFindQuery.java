package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActCreator;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentAct;
import lombok.NonNull;

import java.util.Collection;

public interface TransshipmentActsByExternalCodeFindQuery {

    Collection<TransshipmentAct> perform(@NonNull String externalCode,
                                         @NonNull String codeType,
                                         ActionType actionType,
                                         TransshipmentActCreator creator);
}
