package com.icicall.lukoil.superproject.db.cargoflows;

import com.icicall.lukoil.superproject.application.cargoflows.CargoFlows;
import com.icicall.lukoil.superproject.common.web.cargoflows.CargoFlowSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.cargoflows.CargoFlow;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CARGO_FLOWS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CargoFlowsImpl implements CargoFlows {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    @Transactional
    public CargoFlow add(CargoFlow cargoFlow) {
        return entityManager.merge(cargoFlow);
    }

    @Override
    public List<CargoFlow> getAll(@NonNull CargoFlowSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectFrom(CARGO_FLOWS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, CargoFlow.class);
    }

    private Condition buildCondition(CargoFlowSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getProducer() != null) {
            condition = condition.and(CARGO_FLOWS.PRODUCER_ID.eq(searchCriteria.getProducer().getId()));
        }

        if (searchCriteria.getDeparturePoint() != null) {
            condition = condition.and(CARGO_FLOWS.DEPARTURE_POINT_ID.eq(searchCriteria.getDeparturePoint().getId()));
        }

        if (searchCriteria.getDestinationPoint() != null) {
            condition = condition.and(
                    CARGO_FLOWS.DESTINATION_POINT_ID.eq(searchCriteria.getDestinationPoint().getId()));
        }

        if (searchCriteria.getSalesPlace() != null) {
            condition = condition.and(CARGO_FLOWS.SALES_PLACES_ID.eq(searchCriteria.getSalesPlace().getId()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(CARGO_FLOWS.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
        }

        return condition;
    }

    @Override
    public CargoFlow get(UUID id) {
        return entityManager.find(CargoFlow.class, id);
    }
}
