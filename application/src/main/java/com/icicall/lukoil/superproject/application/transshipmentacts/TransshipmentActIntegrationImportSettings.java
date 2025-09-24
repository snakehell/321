package com.icicall.lukoil.superproject.application.transshipmentacts;

import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.TransshipmentActIntegrationImportSetting;

import java.util.Collection;

public interface TransshipmentActIntegrationImportSettings {

    Collection<TransshipmentActIntegrationImportSetting> find(ActionType actionType);
}
