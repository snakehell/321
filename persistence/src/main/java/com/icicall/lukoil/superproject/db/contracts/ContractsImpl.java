package com.icicall.lukoil.superproject.db.contracts;

import com.icicall.lukoil.superproject.application.contracts.Contracts;
import com.icicall.lukoil.superproject.common.contracts.SearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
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
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static org.jooq.impl.DSL.noCondition;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractsImpl implements Contracts {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Contract> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(CONTRACTS)
                .where(CONTRACTS.CODE.eq(code));

        return jooq.fetchOptional(query, Contract.class);
    }

    @Override
    @Transactional
    public Contract add(Contract contract) {
        return entityManager.merge(contract);
    }

    @Override
    public Contract get(UUID id) {
        return entityManager.find(Contract.class, id);
    }

    @Override
    public Collection<Contract> getAll(@NonNull SearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(CONTRACTS)
                .where(buildCondition(searchCriteria));
        return jooq.fetch(query, Contract.class);
    }

    private Condition buildCondition(SearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getTemplate())) {
            val template = QueryUtils.getPatternToLikeCondition(searchCriteria.getTemplate());
            condition = condition.and(CONTRACTS.CODE.likeIgnoreCase(template)
                    .or(CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(template))
                    .or(CONTRACTS.FULL_NUMBER.likeIgnoreCase(template)));
        }
        return condition;
    }
}
