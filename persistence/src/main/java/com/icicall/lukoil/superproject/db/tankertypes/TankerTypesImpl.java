package com.icicall.lukoil.superproject.db.tankertypes;

import com.icicall.lukoil.superproject.application.tankertypes.TankerTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubSubType;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerSubType;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TANKER_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerTypesImpl implements TankerTypes {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Collection<TankerType> getAll() {
        val query = jooq.create()
                .select()
                .from(TANKER_TYPES);
        return jooq.fetch(query, TankerType.class);
    }

    @Override
    public TankerType getType(@NonNull UUID id) {
        return entityManager.find(TankerType.class, id);
    }

    @Override
    public TankerSubType getSubType(@NonNull UUID id) {
        return entityManager.find(TankerSubType.class, id);
    }

    @Override
    public TankerSubSubType getSubSubType(@NonNull UUID id) {
        return entityManager.find(TankerSubSubType.class, id);
    }
}
