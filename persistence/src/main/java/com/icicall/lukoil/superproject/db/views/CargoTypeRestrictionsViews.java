package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.domain.main.settings.ProjectSetting;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Record;
import org.jooq.Record1;
import org.jooq.Record2;
import org.jooq.Select;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCE_CLASSES;
import static com.icicall.lukoil.superproject.db.Tables.PROJECT_SETTINGS;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE_MTR_CLASS;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.PARENT_CLASS;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.applyUserBasedCondition;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectDistinct;

/**
 * Подзапрос, выдающий ограничения по типам грузов для пользователя,
 * задаваемых с помощью места "Настройки аккаунтов".
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CargoTypeRestrictionsViews {
    /**
     * CTE, формирующее список классов продуктов, доступных пользователю с учетом действующих ограничений.
     * Используется для написания рекурсивного запроса.
     */
    public static CommonTableExpression<? extends Record> getAvailableMtrClassesExpression(String username) {
        final String totalNodesWithRestrictions = "total_nodes_with_restrictions";

        var availableProductClassesCodes = buildUserCargoTypeRestrictions(username);
        val configuredCargoType = coalesce(PROJECT_SETTINGS.NAME, getField(totalNodesWithRestrictions, CARGO_TYPE));

        return name(totalNodesWithRestrictions)
                .as(select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(ID),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME.as(NAME),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.as(CODE),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.as(PARENT_CLASS),
                            availableProductClassesCodes.field(CARGO_TYPE))
                        .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                        .join(availableProductClassesCodes)
                            .on(availableProductClassesCodes.field(CARGO_TYPE_MTR_CLASS)
                                    .eq(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE))
                        .union(select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID,
                                    MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME,
                                    MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE,
                                    getField(totalNodesWithRestrictions, CODE),
                                    configuredCargoType.as(CARGO_TYPE))
                                .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                                .join(getTable(totalNodesWithRestrictions))
                                    .on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.eq(
                                            getField(totalNodesWithRestrictions, CODE)))
                                .leftJoin(PROJECT_SETTINGS)
                                    .on(PROJECT_SETTINGS.TYPE.eq(ProjectSetting.Type.CARGO_TYPE.name())
                                            .and(PROJECT_SETTINGS.VALUE.eq(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE)))
                                .join(USER_RESTRICTION_ELEMENTS).on(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username)
                                        .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.CARGO_TYPE.name()))
                                        .and(USER_RESTRICTION_ELEMENTS.VALUE.eq(configuredCargoType))))
                );
    }

    private static Select<Record2<String, String>> buildUserCargoTypeRestrictions(String username) {
        Condition condition = USER_RESTRICTION_ELEMENTS.USERNAME.eq(username)
                .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.CARGO_TYPE.name()));

        return select(PROJECT_SETTINGS.NAME.as(CARGO_TYPE),
                    PROJECT_SETTINGS.VALUE.as(CARGO_TYPE_MTR_CLASS))
                .from(USER_RESTRICTION_ELEMENTS)
                .join(PROJECT_SETTINGS).on(USER_RESTRICTION_ELEMENTS.VALUE.eq(PROJECT_SETTINGS.NAME))
                    .and(PROJECT_SETTINGS.TYPE.eq(ProjectSetting.Type.CARGO_TYPE.name()))
                .where(applyUserBasedCondition(username, condition));
    }

    public static Select<Record1<String>> buildUniqueUserCargoTypeRestrictions(String username) {
        val userCargoTypeRestrictions = buildUserCargoTypeRestrictions(username);

        return selectDistinct(CARGO_TYPE)
                .from(userCargoTypeRestrictions);
    }
}
