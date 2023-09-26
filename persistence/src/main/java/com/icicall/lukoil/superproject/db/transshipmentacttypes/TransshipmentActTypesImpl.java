package com.icicall.lukoil.superproject.db.transshipmentacttypes;

import com.icicall.lukoil.superproject.application.transshipmentacttypes.TransshipmentActTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transshipmentacts.TransshipmentActType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACT_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransshipmentActTypesImpl implements TransshipmentActTypes {
    Jooq jooq;

    @Override
    public Collection<TransshipmentActType> getAll() {
        val query = jooq.create()
                .selectFrom(TRANSSHIPMENT_ACT_TYPES);
        return jooq.fetch(query, TransshipmentActType.class);
    }
}
