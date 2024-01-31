package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.userrestrictions.UserRestrictionType;
import org.jooq.Condition;
import org.jooq.Field;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

public class ProducerRestrictionsConditionBuilder {
    public static Condition permittedProducersCondition(@NotBlank String username,
                                                        @NotNull Field<UUID> producer) {
        return exists(selectOne()
                        .from(USER_RESTRICTION_ELEMENTS)
                        .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username))
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.PRODUCER.name()))
                        .and(USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(producer)))
                .or(notExists(selectOne()
                        .from(USER_RESTRICTION_ELEMENTS)
                        .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username))
                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.PRODUCER.name()))));
    }
}
