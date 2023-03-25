package com.icicall.lukoil.superproject.db.views;

import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import org.jooq.CommonTableExpression;
import org.jooq.Record;

import javax.validation.constraints.NotBlank;

import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCE_CLASSES;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.GARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.ID;
import static com.icicall.lukoil.superproject.db.views.JooqFields.NAME;
import static com.icicall.lukoil.superproject.db.views.JooqFields.PARENT_CLASS;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.select;

/**
 * Подзапросы, выдающие ограничения по продуктам для пользователя,
 * задаваемых с помощью места "Ограничения пользователей".
 */
public class ProductNodesRestrictionsViews {
    /**
     * CTE, формирующее список классов продуктов, доступных пользователю с учетом действующих ограничений.
     * Используется для написания рекурсивного запроса.
     */
    public static CommonTableExpression<? extends Record> getAvailableMtrClassesExpression(
            @NotBlank String username) {
        final String totalNodesWithRestrictions = "total_nodes_with_restrictions";

        var availableProductClassesCodes = select(USER_RESTRICTION_ELEMENTS.VALUE)
                .from(USER_RESTRICTION_ELEMENTS)
                .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(username))
                .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.PRODUCT_CLASS.name()));

        return name(totalNodesWithRestrictions)
                .as(select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(ID),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME.as(NAME),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.as(CODE),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.as(PARENT_CLASS),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.as(GARGO_TYPE))
                        .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                        .where(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.in(availableProductClassesCodes))
                        .union(select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID,
                                    MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME,
                                    MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE,
                                    getField(totalNodesWithRestrictions, CODE),
                                    getField(totalNodesWithRestrictions, GARGO_TYPE))
                                .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                                .join(getTable(totalNodesWithRestrictions))
                                    .on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.eq(
                                            getField(totalNodesWithRestrictions, CODE))))
                );
    }
}
