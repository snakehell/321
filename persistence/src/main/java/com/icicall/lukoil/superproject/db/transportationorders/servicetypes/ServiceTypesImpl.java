package com.icicall.lukoil.superproject.db.transportationorders.servicetypes;

import com.icicall.lukoil.superproject.application.transportationorders.servicetypes.ServiceTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.ServiceType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SERVICE_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServiceTypesImpl implements ServiceTypes {
    Jooq jooq;

    @Override
    public Optional<ServiceType> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SERVICE_TYPES)
                .where(SERVICE_TYPES.CODE.equalIgnoreCase(code));

        return jooq.fetchOptional(query, ServiceType.class);
    }

}
