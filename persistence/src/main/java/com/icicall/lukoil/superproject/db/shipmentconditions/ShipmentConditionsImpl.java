package com.icicall.lukoil.superproject.db.shipmentconditions;

import com.icicall.lukoil.superproject.application.shipmentconditions.ShipmentConditions;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shipmentconditions.ShipmentCondition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENT_CONDITIONS;
import static com.icicall.lukoil.superproject.db.views.ShipmentRestrictionView.buildShipmentRestriction;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentConditionsImpl implements ShipmentConditions {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<ShipmentCondition> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SHIPMENT_CONDITIONS)
                .where(SHIPMENT_CONDITIONS.CODE.eq(code));

        return jooq.fetchOptional(query, ShipmentCondition.class);
    }

    @Override
    public Collection<ShipmentCondition> getAll() {
        val query = jooq.create()
                .select()
                .from(SHIPMENT_CONDITIONS);
        return jooq.fetch(query, ShipmentCondition.class);
    }

    @Override
    public Collection<ShipmentCondition> getAllWithRestrictions(@NonNull String username) {
        val shipmentConditionWithRestriction = buildShipmentRestriction(username);
        val query = jooq.create()
                .select()
                .from(shipmentConditionWithRestriction);
        return jooq.fetch(query, ShipmentCondition.class);
    }

    @Override
    public ShipmentCondition get(UUID id) {
        return entityManager.find(ShipmentCondition.class, id);
    }
}
