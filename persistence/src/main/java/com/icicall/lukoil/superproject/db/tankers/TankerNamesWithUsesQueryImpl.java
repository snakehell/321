package com.icicall.lukoil.superproject.db.tankers;

import com.icicall.lukoil.superproject.application.tankers.TankerNamesWithUsesQuery;
import com.icicall.lukoil.superproject.db.Jooq;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static com.icicall.lukoil.superproject.db.Tables.TANKERLOADS;
import static com.icicall.lukoil.superproject.db.Tables.TANKER_NAMES;
import static com.icicall.lukoil.superproject.db.Tables.TRANSSHIPMENT_ACTS;

import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.buildTankerNamesDateCondition;
import static com.icicall.lukoil.superproject.db.tankers.TankerNamesView.getTankerloadDateForTankerName;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerNamesWithUsesQueryImpl implements TankerNamesWithUsesQuery {

    Jooq jooq;

    @Override
    public List<UUID> perform(Integer tankerId) {
        var query = jooq.create()
                .select(TANKER_NAMES.ID)
                .from(TANKER_NAMES)
                .where(TANKER_NAMES.TANKER_ID.eq(tankerId)
                        .and(exists(selectOne()
                                .from(SHIPMENTS)
                                .where(SHIPMENTS.TANKER_ID.eq(tankerId)
                                        .and(buildTankerNamesDateCondition(SHIPMENTS.SHIPMENT_DATE))))
                                .or(exists(selectOne()
                                        .from(TRANSSHIPMENT_ACTS)
                                        .where(TRANSSHIPMENT_ACTS.TANKER_ID.eq(tankerId)
                                                .and(buildTankerNamesDateCondition(TRANSSHIPMENT_ACTS.DATE)))))
                                .or(exists(selectOne()
                                        .from(TANKERLOADS)
                                        .where(TANKERLOADS.TANKER_ID.eq(tankerId)
                                                .and(buildTankerNamesDateCondition(
                                                        getTankerloadDateForTankerName(TANKERLOADS))))))));

        return query.fetch(TANKER_NAMES.ID);
    }
}
