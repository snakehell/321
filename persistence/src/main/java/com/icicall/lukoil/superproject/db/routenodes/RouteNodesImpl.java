package com.icicall.lukoil.superproject.db.routenodes;

import com.icicall.lukoil.superproject.application.routenodes.RouteNodes;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Record1;
import org.jooq.SelectConditionStep;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.EXTERNAL_ENCODING_DICTIONARIES;
import static com.icicall.lukoil.superproject.db.Tables.ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.tables.CounterpartiesRouteNodes.COUNTERPARTIES_ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.views.JooqFields.COUNT;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.RouteNodeRestrictionConditionBuilder.permittedRouteNodePointTypeCondition;
import static org.jooq.impl.DSL.count;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RouteNodesImpl implements RouteNodes {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<RouteNode> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(ROUTE_NODES)
                .where(ROUTE_NODES.CODE.eq(code));

        return jooq.fetchOptional(query, RouteNode.class);
    }

    @Override
    public Optional<RouteNode> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        val query = jooq.create()
                .select(ROUTE_NODES.asterisk())
                .from(ROUTE_NODES)
                .join(EXTERNAL_ENCODING_DICTIONARIES)
                .on(EXTERNAL_ENCODING_DICTIONARIES.DICTIONARY_CODE.eq(ROUTE_NODES.CODE))
                .and(EXTERNAL_ENCODING_DICTIONARIES.DOCUMENT_TYPE
                        .eq(ExternalEncodingDictionaryDocumentType.ROUTE_NODE.name()))
                .where(EXTERNAL_ENCODING_DICTIONARIES.EXTERNAL_CODE.eq(code))
                .and(EXTERNAL_ENCODING_DICTIONARIES.BELONGING.eq(externalEncodingDictionaryBelonging.name()));

        return jooq.fetchOptional(query, RouteNode.class);
    }

    @Override
    public Optional<RouteNode> find(@NonNull RouteNodeSearchCriteria searchCriteria) {
        val filteredRouteNodes = select(ROUTE_NODES.ID.as(ID),
                    count().over().as(COUNT))
                .from(ROUTE_NODES)
                .where(buildCondition(searchCriteria));

        val query = jooq.create()
                .select(ROUTE_NODES.asterisk())
                .from(ROUTE_NODES)
                .join(filteredRouteNodes).on(filteredRouteNodes.field(ID).eq(ROUTE_NODES.ID))
                .where(filteredRouteNodes.field(COUNT).eq(1));

        return jooq.fetchOptional(query, RouteNode.class);
    }

    @Override
    @Transactional
    public RouteNode add(RouteNode routeNode) {
        return entityManager.merge(routeNode);
    }

    @Override
    public RouteNode get(UUID id) {
        return entityManager.find(RouteNode.class, id);
    }

    @Override
    public Collection<RouteNode> getAll(@NonNull RouteNodeSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(ROUTE_NODES)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, RouteNode.class);
    }

    private Condition buildCondition(RouteNodeSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (searchCriteria.getPointType() != null) {
            condition = condition.and(permittedRouteNodePointTypeCondition(searchCriteria.getUsername(),
                    searchCriteria.getPointType(), ROUTE_NODES.ID));
        }

        if (StringUtils.hasText(searchCriteria.getNameOrKnoteTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameOrKnoteTemplate());

            condition = condition.and(ROUTE_NODES.NAME.likeIgnoreCase(template)
                    .or(ROUTE_NODES.KNOTE.likeIgnoreCase(template)));
        }

        if (StringUtils.hasText(searchCriteria.getCode())) {
            condition = condition.and(ROUTE_NODES.CODE.eq(searchCriteria.getCode()));
        }

        if (StringUtils.hasText(searchCriteria.getKnote())) {
            condition = condition.and(ROUTE_NODES.KNOTE.equalIgnoreCase(searchCriteria.getKnote().strip()));
        }

        if (searchCriteria.getCounterpartyLinkSearchCondition() != null) {
            if (searchCriteria.getCounterpartyLinkSearchCondition().isAddable()) {
                condition = condition.and(exists(buildCounterpartyCondition(searchCriteria
                        .getCounterpartyLinkSearchCondition().getCounterpartyId())));
            } else {
                condition = condition.and(notExists(buildCounterpartyCondition(searchCriteria
                        .getCounterpartyLinkSearchCondition().getCounterpartyId())));
            }
        }

        if (searchCriteria.getTransportationType() != null) {
            condition = condition.and(
                    ROUTE_NODES.TRANSPORTATION_TYPE.eq(searchCriteria.getTransportationType().name()));

            if (searchCriteria.getCargoType() != null
                    && searchCriteria.getTransportationType() == TransportationType.PIPE) {
                condition = condition.and(ROUTE_NODES.CARGO_TYPE.eq(searchCriteria.getCargoType().name()));
            }
        }

        if (StringUtils.hasText(searchCriteria.getName())) {
            condition = condition.and(ROUTE_NODES.NAME.eq(searchCriteria.getName().strip()));
        }

        if (Boolean.TRUE.equals(searchCriteria.getOnlyActive())) {
            condition = condition.and(ROUTE_NODES.ACTIVE.isTrue());
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getIds())) {
            condition = condition.and(ROUTE_NODES.ID.in(searchCriteria.getIds()));
        }

        return condition;
    }

    private SelectConditionStep<Record1<Integer>> buildCounterpartyCondition(@NonNull UUID id) {
        return selectOne()
                .from(COUNTERPARTIES_ROUTE_NODES)
                .where(COUNTERPARTIES_ROUTE_NODES.COUNTERPARTY_ID.eq(id))
                .and(COUNTERPARTIES_ROUTE_NODES.ROUTE_NODE_ID.eq(ROUTE_NODES.ID));
    }
}
