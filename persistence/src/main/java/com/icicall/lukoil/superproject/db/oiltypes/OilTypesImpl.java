package com.icicall.lukoil.superproject.db.oiltypes;

import com.icicall.lukoil.superproject.application.oiltypes.OilTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.oiltypes.OilType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.OIL_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OilTypesImpl implements OilTypes {
    Jooq jooq;
    EntityManager entityManager;


    @Override
    public Optional<OilType> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(OIL_TYPES)
                .where(OIL_TYPES.CODE.eq(code));

        return jooq.fetchOptional(query, OilType.class);
    }

    @Override
    public OilType add(OilType oilType) {
        return entityManager.merge(oilType);
    }
}
