package com.icicall.lukoil.superproject.db.userrestrictions;

import com.icicall.lukoil.superproject.application.administration.userrestrictions.UserRestrictions;
import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionsSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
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
import static org.jooq.impl.DSL.noCondition;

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

    private Condition buildCondition(UserRestrictionsSearchCriteria searchCriteria) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getUsername())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getUsername());

            condition = condition.and(USER_RESTRICTIONS.USERNAME.likeIgnoreCase(pattern));
        }

        return condition;
    }
}
