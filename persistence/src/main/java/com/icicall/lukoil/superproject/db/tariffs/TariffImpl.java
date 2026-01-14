package com.icicall.lukoil.superproject.db.tariffs;

import com.icicall.lukoil.superproject.application.tariffs.Tariffs;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.TARIFFS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffImpl implements Tariffs {
    Jooq jooq;

    @Override
    public Collection<Tariff> findTariffsOnDate(@NonNull Collection<UUID> tariffSectionIds, @NonNull LocalDate onDate) {
        var query = jooq.create()
                .select()
                .distinctOn(TARIFFS.TARIFF_SECTION_ID, TARIFFS.SERVICE_TYPE_ID)
                .from(TARIFFS)
                .where(TARIFFS.TARIFF_SECTION_ID.in(tariffSectionIds)
                        .and(TARIFFS.START_DATE.le(onDate)))
                .orderBy(TARIFFS.TARIFF_SECTION_ID, TARIFFS.SERVICE_TYPE_ID, TARIFFS.START_DATE.desc());

        return jooq.fetch(query, Tariff.class);
    }
}
