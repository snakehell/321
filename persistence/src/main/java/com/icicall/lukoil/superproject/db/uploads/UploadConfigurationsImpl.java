package com.icicall.lukoil.superproject.db.uploads;

import com.icicall.lukoil.superproject.application.uploads.UploadConfigurations;
import com.icicall.lukoil.superproject.common.uploads.DataType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uploads.UploadConfiguration;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotNull;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.UPLOAD_CONFIGURATIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadConfigurationsImpl implements UploadConfigurations {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<UploadConfiguration> find(DataType dataType) {
        val query = jooq.create()
                .selectFrom(UPLOAD_CONFIGURATIONS)
                .where(UPLOAD_CONFIGURATIONS.DATA_TYPE.eq(dataType.name()));

        return jooq.fetch(query, UploadConfiguration.class);
    }

    @Override
    public UploadConfiguration get(@NotNull UUID id) {
        return entityManager.find(UploadConfiguration.class, id);
    }
}
