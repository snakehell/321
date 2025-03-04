package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

/**
 * Для ограничений по транспортным узлам используется отдельный класс.
 * {@link RouteNodeRestrictionConditionBuilder}
 */
public class UserRestrictionConditionBuilder {

    public static <T> Condition buildUserRestrictionCondition(@NonNull String username,
                                                              @NonNull Field<T> targetId,
                                                              @NonNull Class<T> castClass,
                                                              @NonNull UserRestrictionType userRestrictionType) {
        return buildUserRestrictionCondition(cast(username, String.class), targetId, castClass, userRestrictionType);
    }

    public static <T> Condition buildUserRestrictionCondition(@NonNull Field<String> username,
                                                              @NonNull Field<T> targetId,
                                                              @NonNull Class<T> castClass,
                                                              @NonNull UserRestrictionType userRestrictionType) {
        return exists(selectOne()
                        .from(USER_RESTRICTION_ELEMENTS)
                        .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username))
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(userRestrictionType.name()))
                        .and(USER_RESTRICTION_ELEMENTS.VALUE.cast(castClass).eq(targetId)))
                .or(notExists(selectOne()
                        .from(USER_RESTRICTION_ELEMENTS)
                        .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username))
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(userRestrictionType.name()))));
    }
}
