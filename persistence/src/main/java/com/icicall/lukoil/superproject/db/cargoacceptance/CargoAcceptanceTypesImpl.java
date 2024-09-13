package com.icicall.lukoil.superproject.db.cargoacceptance;

import com.icicall.lukoil.superproject.application.cargoacceptance.CargoAcceptanceTypes;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.tankerloads.CargoAcceptanceType;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_ACCEPTANCE_TYPES;
import static com.icicall.lukoil.superproject.db.cargoacceptance.CargoAcceptanceTypeInfoView.buildCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoAcceptanceTypesImpl implements CargoAcceptanceTypes {

    Jooq jooq;
    EntityManager entityManager;

    @Override
    public List<CargoAcceptanceType> getAll(@NonNull CargoAcceptanceTypeSearchCriteria searchCriteria) {
        var query = jooq.create()
                .select()
                .from(CARGO_ACCEPTANCE_TYPES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, CargoAcceptanceType.class);
    }

    @Override
    public CargoAcceptanceType get(@NonNull UUID id) {
        return entityManager.find(CargoAcceptanceType.class, id);
    }

    @Override
    @Transactional
    public CargoAcceptanceType add(CargoAcceptanceType cargoAcceptanceType) {
        return entityManager.merge(cargoAcceptanceType);
    }

    @Override
    @Transactional
    public void remove(@NonNull UUID id) {
        val entity = get(id);

        if (entity == null) {
            return;
        }

        entityManager.remove(entity);
    }

    @Override
    public boolean isNameUsed(@NonNull UUID excludedId, @NotBlank String name) {
        return jooq.create()
                .fetchExists(selectOne()
                        .from(CARGO_ACCEPTANCE_TYPES)
                        .where(CARGO_ACCEPTANCE_TYPES.ID.ne(excludedId))
                        .and(CARGO_ACCEPTANCE_TYPES.NAME.eq(name)));
    }
}
