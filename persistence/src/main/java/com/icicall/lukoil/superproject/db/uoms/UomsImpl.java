package com.icicall.lukoil.superproject.db.uoms;

import com.icicall.lukoil.superproject.application.uoms.Uoms;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.UOMS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UomsImpl implements Uoms {
    Jooq jooq;

    @Override
    public Optional<Uom> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(UOMS)
                .where(UOMS.CODE.eq(code));

        return jooq.fetchOptional(query, Uom.class);
    }
}
