package com.icicall.lukoil.superproject.db.userrestrictions;

import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictions;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestriction;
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

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTIONS;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserRestrictionsImpl implements UserRestrictions {
    EntityManager entityManager;
    Jooq jooq;

    @Override
    public Collection<UserRestriction> getAll(@NonNull UserRestrictionsSearchCriteria searchCriteria) {
        val query = jooq.create()
                .select()
                .from(USER_RESTRICTIONS)
                .where(buildCondition(searchCriteria));

        return jooq.fetch(query, UserRestriction.class);
    }

    @Override
    public Collection<String> getUsersWithRestrictions() {
        return jooq.create()
                .select(USER_RESTRICTIONS.USERNAME)
                .from(USER_RESTRICTIONS)
                .fetch(USER_RESTRICTIONS.USERNAME);
    }

    @Override
    public UserRestriction get(@NonNull String username) {
        return entityManager.find(UserRestriction.class, username);
    }

    @Override
    @Transactional
    public UserRestriction add(UserRestriction userRestriction) {
        return entityManager.merge(userRestriction);
    }

    @Override
    public boolean isRestrictionExists(@NonNull UserRestrictionsSearchCriteria searchCriteria) {
        val query = jooq.create()
                .selectOne()
                .from(USER_RESTRICTIONS)
                .where(buildCondition(searchCriteria));

        return jooq.create().fetchExists(query);
    }

    private Condition buildCondition(UserRestrictionsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getUsername())) {
            condition = condition.and(USER_RESTRICTIONS.USERNAME.eq(searchCriteria.getUsername()));
        }

        if (searchCriteria.getTypePresence() != null) {
            condition = condition.andExists(selectOne()
                    .from(USER_RESTRICTION_ELEMENTS)
                    .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(USER_RESTRICTIONS.USERNAME)
                            .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(searchCriteria.getTypePresence().name()))));
        }

        return condition;
    }
}
