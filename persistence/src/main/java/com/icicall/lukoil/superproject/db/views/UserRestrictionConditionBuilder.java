package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import java.util.function.Supplier;

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.falseCondition;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserRestrictionConditionBuilder {

    public static <T> Condition buildUserRestrictionCondition(String username,
                                                              @NonNull Field<T> targetId,
                                                              @NonNull Class<T> castClass,
                                                              @NonNull UserRestrictionType userRestrictionType) {

        return applyUserBasedCondition(username,
                buildUserRestrictionCondition(cast(username, String.class), targetId, castClass, userRestrictionType));
    }

    public static <T> Condition buildUserRestrictionCondition(@NonNull Field<String> username,
                                                              @NonNull Field<T> targetId,
                                                              @NonNull Class<T> castClass,
                                                              @NonNull UserRestrictionType userRestrictionType) {
        Condition isMatchedByRestriction = exists(checkRestrictionExists(username,
                userRestrictionType,
                USER_RESTRICTION_ELEMENTS.VALUE.cast(castClass).eq(targetId)));

        Condition hasNoRestrictions = notExists(checkRestrictionExists(username, userRestrictionType));

        return isMatchedByRestriction
                .or(hasNoRestrictions);
    }

    public static Condition applyUserBasedCondition(String username, @NonNull Condition condition) {

        return applyUserBasedCondition(username, () -> condition);
    }

    public static Condition applyUserBasedCondition(String username, @NonNull Supplier<Condition> conditionSupplier) {

        return StringUtils.isBlank(username)
                ? falseCondition()
                : conditionSupplier.get();
    }

    public static Select<? extends Record> checkRestrictionExists(
            String username,
            @NonNull UserRestrictionType userRestrictionType,
            @NonNull Condition targetCondition) {

        return checkRestrictionExists(cast(username, String.class), userRestrictionType, targetCondition);
    }

    public static Select<? extends Record> checkRestrictionExists(
            String username,
            @NonNull UserRestrictionType userRestrictionType) {

        return checkRestrictionExists(cast(username, String.class), userRestrictionType);
    }

    public static Select<? extends Record> checkRestrictionExists(@NonNull Field<String> username,
                                                                  @NonNull UserRestrictionType userRestrictionType) {

        return checkRestrictionExists(username, userRestrictionType, noCondition());
    }

    public static Select<? extends Record> checkRestrictionExists(@NonNull Field<String> username,
                                                                  @NonNull UserRestrictionType userRestrictionType,
                                                                  @NonNull Condition targetCondition) {

        return selectOne()
                .from(USER_RESTRICTION_ELEMENTS)
                .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username)
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(userRestrictionType.name()))
                        .and(targetCondition));
    }
}
