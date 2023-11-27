package com.icicall.lukoil.superproject.db.cargotyperestrictions;

import com.icicall.lukoil.superproject.application.cargotypes.UserCargoTypeRestrictionsQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.converters.CargoTypeConverter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.buildUniqueUserCargoTypeRestrictions;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCargoTypeRestrictionsQueryImpl implements UserCargoTypeRestrictionsQuery {
    Jooq jooq;

    @Override
    public List<CargoType> perform(String username) {
        val cargoTypeConverter = new CargoTypeConverter();
        val userCargoTypeRestrictions = buildUniqueUserCargoTypeRestrictions(username);

        return jooq.create()
                .select(userCargoTypeRestrictions.field(CARGO_TYPE))
                .from(userCargoTypeRestrictions)
                .fetch(r -> r.get(userCargoTypeRestrictions.field(CARGO_TYPE), cargoTypeConverter));
    }
}
