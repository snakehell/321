package com.icicall.lukoil.superproject.db.tankerloads;

import com.icicall.lukoil.superproject.application.tankerloads.CargoAcceptanceTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.CargoAcceptanceType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_ACCEPTANCE_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoAcceptanceTypesImpl implements CargoAcceptanceTypes {

    Jooq jooq;

    @Override
    public List<CargoAcceptanceType> getAll() {
        var query = jooq.create()
                .select()
                .from(CARGO_ACCEPTANCE_TYPES);
        return jooq.fetch(query, CargoAcceptanceType.class);
    }
}
