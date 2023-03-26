package com.icicall.lukoil.superproject.db.shipments;

import com.icicall.lukoil.superproject.application.shipments.Shipments;
import com.icicall.lukoil.superproject.common.web.shipments.ShipmentSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.shipments.Shipment;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.SHIPMENTS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShipmentsImpl implements Shipments {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Shipment> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(SHIPMENTS)
                .where(SHIPMENTS.CODE.eq(code));

        return jooq.fetchOptional(query, Shipment.class);
    }

    public Collection<Shipment> getAllByTicketCode(String ticketCode) {
        val query = jooq.create()
                .selectFrom(SHIPMENTS)
                .where(SHIPMENTS.TICKET_CODE.eq(ticketCode));

        return jooq.fetch(query, Shipment.class);
    }

    @Override
    @Transactional
    public Shipment add(Shipment shipment) {
        return entityManager.merge(shipment);
    }

    @Override
    @Transactional
    public void remove(Shipment shipment) {
        entityManager.remove(shipment);
    }

    @Override
    public Collection<Shipment> getAll(@NonNull ShipmentSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(SHIPMENTS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Shipment.class);
    }

    private Condition buildCondition(ShipmentSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.or(SHIPMENTS.CODE.eq(searchCriteria.getCode()));
        }

        if (searchCriteria.getIds() != null) {
            condition = condition.and(SHIPMENTS.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }
}
