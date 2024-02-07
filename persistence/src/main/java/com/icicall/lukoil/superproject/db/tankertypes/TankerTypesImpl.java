package com.icicall.lukoil.superproject.db.tankertypes;

import com.icicall.lukoil.superproject.application.tankertypes.TankerTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankers.TankerType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.TANKER_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerTypesImpl implements TankerTypes {
    Jooq jooq;

    @Override
    public Collection<TankerType> getAll() {
        val query = jooq.create()
                .select()
                .from(TANKER_TYPES);
        return jooq.fetch(query, TankerType.class);
    }
}
