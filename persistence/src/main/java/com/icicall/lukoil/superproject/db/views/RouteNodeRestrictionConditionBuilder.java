package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.common.web.enums.RouteNodePointType;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.NonNull;
import org.jooq.Condition;
import org.jooq.Field;

import java.util.UUID;

import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ROUTE_NODES;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.applyUserBasedCondition;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

public class RouteNodeRestrictionConditionBuilder {

    public static Condition permittedRouteNodePointTypeCondition(String username,
                                                                 @NonNull RouteNodePointType pointType,
                                                                 @NonNull Field<UUID> pointId) {
        Field<UUID> targetId = pointType == RouteNodePointType.DEPARTURE_POINT
                ? USER_RESTRICTION_ROUTE_NODES.DEPARTURE_POINT_ID
                : USER_RESTRICTION_ROUTE_NODES.DESTINATION_POINT_ID;

        return applyUserBasedCondition(username,
                routeNodeCondition(cast(username, String.class), buildFieldCondition(pointId, targetId)));
    }

    public static Condition permittedRouteNodeCondition(String username,
                                                        @NonNull Field<UUID> departurePoint,
                                                        @NonNull Field<UUID> destinationPoint) {
        return applyUserBasedCondition(username,
                routeNodeCondition(cast(username, String.class), buildFullCondition(departurePoint, destinationPoint)));
    }

    public static Condition permittedRouteNodeCondition(@NonNull Field<String> username,
                                                        @NonNull Field<UUID> departurePoint,
                                                        @NonNull Field<UUID> destinationPoint) {
        return routeNodeCondition(username, buildFullCondition(departurePoint, destinationPoint));
    }

    private static Condition routeNodeCondition(Field<String> username, Condition routeNodeCondition) {
        return exists(selectOne()
                .from(USER_RESTRICTION_ELEMENTS)
                .join(USER_RESTRICTION_ROUTE_NODES)
                .on(USER_RESTRICTION_ELEMENTS.VALUE.cast(UUID.class).eq(USER_RESTRICTION_ROUTE_NODES.ID))
                .where(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.ROUTE_NODES.name())
                        .and(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username))
                        .and(routeNodeCondition)))
                .or(notExists(selectOne()
                        .from(USER_RESTRICTION_ELEMENTS)
                        .where(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.ROUTE_NODES.name())
                                .and(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username)))));
    }

    /**
     * Проверка совпадают ли пункт отправления и пункт назначения со значениями, заданными в ограничении пользователя.
     * Если в таблице ограничений транспортных узлов одно из полей пункта назначения равно null,
     * то соответствующий ему в проверке транспортных узел может быть любым.
     */
    private static Condition buildFullCondition(Field<UUID> departurePoint, Field<UUID> destinationPoint) {
        return buildFieldCondition(departurePoint, USER_RESTRICTION_ROUTE_NODES.DEPARTURE_POINT_ID)
                .and(buildFieldCondition(destinationPoint, USER_RESTRICTION_ROUTE_NODES.DESTINATION_POINT_ID));
    }

    /**
     * Если в таблице ограничений транспортных узлов в выбранной колонке есть поле со значением null,
     * то метод должен возвращать true для любых входящих транспортных узлов.
     */
    private static Condition buildFieldCondition(Field<UUID> sourceField, Field<UUID> targetField) {
        return (sourceField.isNull().and(targetField.isNull())).or(sourceField.eq(coalesce(targetField, sourceField)));
    }
}
