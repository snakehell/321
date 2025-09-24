package com.icicall.lukoil.superproject.db.transshipmentacts;

import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActIntegrationImportSettings;
import com.icicall.lukoil.superproject.common.web.cargomovement.ActionType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.integration.TransshipmentActIntegrationImportSetting;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_INTEGRATION_IMPORT_SETTINGS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActIntegrationImportSettingsImpl implements TransshipmentActIntegrationImportSettings {
    Jooq jooq;

    @Override
    public Collection<TransshipmentActIntegrationImportSetting> find(ActionType actionType) {
        val query = jooq.create()
                .selectFrom(TRANSSHIPMENT_ACT_INTEGRATION_IMPORT_SETTINGS)
                .where(TRANSSHIPMENT_ACT_INTEGRATION_IMPORT_SETTINGS.ACTION_TYPE.eq(actionType.name()));

        return jooq.fetch(query, TransshipmentActIntegrationImportSetting.class);
    }
}
