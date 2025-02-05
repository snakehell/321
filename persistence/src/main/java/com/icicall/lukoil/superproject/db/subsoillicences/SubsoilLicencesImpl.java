package com.icicall.lukoil.superproject.db.subsoillicences;

import com.icicall.lukoil.superproject.application.subsoillicences.SubsoilLicences;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SUBSOIL_LICENCES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubsoilLicencesImpl implements SubsoilLicences {
    Jooq jooq;
    EntityManager em;

    @Override
    public Optional<SubsoilLicence> findByCode(Integer code) {
        val query = jooq.create()
                .selectFrom(SUBSOIL_LICENCES)
                .where(SUBSOIL_LICENCES.CODE.eq(code));

        return jooq.fetchOptional(query, SubsoilLicence.class);
    }

    @Override
    public SubsoilLicence add(SubsoilLicence subsoilLicence) {
        return em.merge(subsoilLicence);
    }
}
