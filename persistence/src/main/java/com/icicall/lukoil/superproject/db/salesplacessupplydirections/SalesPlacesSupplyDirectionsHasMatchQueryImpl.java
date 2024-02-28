package com.icicall.lukoil.superproject.db.salesplacessupplydirections;

import com.icicall.lukoil.superproject.application.salesplacessupplydirections.SalesPlacesSupplyDirectionsHasMatchQuery;
import com.icicall.lukoil.superproject.db.Jooq;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.tables.SalesPlacesSupplyDirections.SALES_PLACES_SUPPLY_DIRECTIONS;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SalesPlacesSupplyDirectionsHasMatchQueryImpl implements SalesPlacesSupplyDirectionsHasMatchQuery {
    Jooq jooq;

    @Override
    public boolean perform(@NonNull UUID matchingId) {
        var query = jooq.create()
                .selectOne()
                .from(SALES_PLACES_SUPPLY_DIRECTIONS)
                .where(SALES_PLACES_SUPPLY_DIRECTIONS.SALES_PLACE_ID.eq(matchingId)
                        .or(SALES_PLACES_SUPPLY_DIRECTIONS.SUPPLY_DIRECTION_ID.eq(matchingId)));

        return jooq.create().fetchExists(query);
    }
}
