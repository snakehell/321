package com.icicall.lukoil.superproject.db.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodesGetQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.settings.ProjectSetting;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record8;
import org.jooq.SelectJoinStep;
import org.jooq.Table;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDocumentType.DICTIONARY;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCE_CLASSES;
import static com.icicall.lukoil.superproject.db.Tables.PROJECT_SETTINGS;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static com.icicall.lukoil.superproject.db.views.UserRestrictionConditionBuilder.buildUserRestrictionCondition;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.castNull;
import static org.jooq.impl.DSL.coalesce;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.withRecursive;
import static org.springframework.util.StringUtils.hasLength;

@Component
@RequiredArgsConstructor
public class MaterialTechnicalResourceNodesGetQueryImpl implements MaterialTechnicalResourceNodesGetQuery {
    private static final Field<UUID> ID = field("id", UUID.class);
    private static final Field<String> NAME = field("name", String.class);
    private static final Field<String> CODE = field("code", String.class);
    private static final Field<UUID> PARENT_ID = field("parentId", UUID.class);
    private static final Field<Boolean> ACTIVE = field("active", Boolean.class);
    private static final Field<Boolean> PRODUCT_CLASS = field("product_class", Boolean.class);
    private static final Field<String> CARGO_TYPE = field("cargo_type", String.class);
    private static final Field<Boolean> SELECTABLE = field("selectable", Boolean.class);
    private static final String FILTERED_NODES_WITH_CHILDREN = "filtered_nodes_with_children";
    private static final String FILTERED_NODES = "filtered_nodes";
    private static final String LEAF_PRODUCTS = "leaf_products";
    private static final String RESULTS = "results";
    private static final String FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN =
            "filtered_nodes_where_only_leaf_product_children";

    private final Jooq jooq;

    public List<MaterialTechnicalResourceNodeDto> perform(
            @NonNull MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        if (searchCriteria.isFilterEmptyNodes()) {
            return getWithoutEmptyNodes(searchCriteria);
        }

        return getAllFilteredNodes(searchCriteria);
    }

    private List<MaterialTechnicalResourceNodeDto> getWithoutEmptyNodes(
            @NonNull MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        var totalNodesTable = getTotalNodesWithRestrictionsTable(searchCriteria);
        var filteredNodesTable = getFilteredNodesTable(searchCriteria, totalNodesTable);

        return jooq.create()
                .withRecursive(FILTERED_NODES_WITH_CHILDREN,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(filteredNodesTable)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(CARGO_TYPE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS),
                                totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(FILTERED_NODES_WITH_CHILDREN))
                                .on(totalNodesTable.field(PARENT_ID)
                                        .eq(getField(FILTERED_NODES_WITH_CHILDREN, ID)))
                        )
                )
                .with(LEAF_PRODUCTS,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(FILTERED_NODES_WITH_CHILDREN)
                        .where(getField(FILTERED_NODES_WITH_CHILDREN, PRODUCT_CLASS).isFalse()))
                .with(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(LEAF_PRODUCTS)
                        .union(getSelectFrom(FILTERED_NODES_WITH_CHILDREN)
                                .join(getTable(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN))
                                .on(getField(FILTERED_NODES_WITH_CHILDREN, ID)
                                        .eq(getField(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN, PARENT_ID)))
                        )
                )
                .with(RESULTS,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(CARGO_TYPE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS),
                                totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(RESULTS))
                                .on(totalNodesTable.field(ID)
                                        .eq(getField(RESULTS, PARENT_ID)))
                        )
                )
                .select(ID,
                        NAME,
                        CODE,
                        CARGO_TYPE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS,
                        SELECTABLE)
                .from(getTable(RESULTS))
                .groupBy(ID, NAME, CODE, CARGO_TYPE, PARENT_ID, ACTIVE, PRODUCT_CLASS, SELECTABLE)
                .fetchInto(MaterialTechnicalResourceNodeDto.class);
    }

    private List<MaterialTechnicalResourceNodeDto> getAllFilteredNodes(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        var totalNodesTable = getTotalNodesWithRestrictionsTable(searchCriteria);
        var filteredNodesTable = getFilteredNodesTable(searchCriteria, totalNodesTable);

        return jooq.create()
                .withRecursive(FILTERED_NODES_WITH_CHILDREN,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(filteredNodesTable)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(CARGO_TYPE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS),
                                totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(FILTERED_NODES_WITH_CHILDREN))
                                .on(totalNodesTable.field(PARENT_ID)
                                        .eq(getField(FILTERED_NODES_WITH_CHILDREN, ID)))
                        )
                )
                .with(RESULTS,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(FILTERED_NODES_WITH_CHILDREN)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(CARGO_TYPE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS),
                                totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(RESULTS))
                                .on(totalNodesTable.field(ID)
                                        .eq(getField(RESULTS, PARENT_ID)))
                        )
                )
                .select(ID,
                        NAME,
                        CODE,
                        CARGO_TYPE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS)
                .from(getTable(RESULTS))
                .groupBy(ID, NAME, CODE, CARGO_TYPE, PARENT_ID, ACTIVE, PRODUCT_CLASS)
                .fetchInto(MaterialTechnicalResourceNodeDto.class);
    }

    //TODO: refactor as CommonTableExpression
    private Table<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>>
            getTotalNodesWithRestrictionsTable(MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {

        var parentProductClasses = MATERIAL_TECHNICAL_RESOURCE_CLASSES.as("parent_product_classes");
        val cargoTypesSettings = PROJECT_SETTINGS.as("cargo_types_settings");

        var totalNodes = select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(ID),
                MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME.as(NAME),
                MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.as(CODE),
                cargoTypesSettings.NAME.as(CARGO_TYPE),
                parentProductClasses.ID.as(PARENT_ID),
                cast(true, Boolean.class).as(ACTIVE),
                cast(true, Boolean.class).as(PRODUCT_CLASS),
                cast(false, Boolean.class).as(SELECTABLE))
                .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                .leftJoin(parentProductClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.eq(parentProductClasses.CODE))
                .leftJoin(cargoTypesSettings).on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.eq(cargoTypesSettings.VALUE))
                    .and(cargoTypesSettings.TYPE.eq(ProjectSetting.Type.CARGO_TYPE.name()))
                .union(select(MATERIAL_TECHNICAL_RESOURCES.ID.as(ID),
                        MATERIAL_TECHNICAL_RESOURCES.NAME.as(NAME),
                        MATERIAL_TECHNICAL_RESOURCES.CODE.as(CODE),
                        castNull(String.class).as(CARGO_TYPE),
                        MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(PARENT_ID),
                        MATERIAL_TECHNICAL_RESOURCES.ACTIVE.as(ACTIVE),
                        cast(false, Boolean.class).as(PRODUCT_CLASS),
                        MATERIAL_TECHNICAL_RESOURCES.SELECTABLE.as(SELECTABLE))
                        .from(MATERIAL_TECHNICAL_RESOURCES)
                        .join(MATERIAL_TECHNICAL_RESOURCE_CLASSES).on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE
                                .eq(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE))
                ).asTable("total_nodes");

        String totalNodesWithRestrictions = "total_nodes_with_restrictions";

        Condition condition = totalNodes.field(PRODUCT_CLASS).isTrue();

        if (searchCriteria.getDocumentType() == DICTIONARY) {
            condition = condition.and(totalNodes.field(CODE).in(select(PROJECT_SETTINGS.VALUE)
                    .from(PROJECT_SETTINGS)
                    .where(PROJECT_SETTINGS.TYPE.eq(ProjectSetting.Type.ROOT_MTR_CLASS.name()))));
        } else {
            condition = condition.and(totalNodes.field(CARGO_TYPE).in(select(USER_RESTRICTION_ELEMENTS.VALUE)
                    .from(USER_RESTRICTION_ELEMENTS)
                    .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(searchCriteria.getUsername()))
                    .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.CARGO_TYPE.name()))));
        }

        return withRecursive(totalNodesWithRestrictions,
                ID.getName(),
                NAME.getName(),
                CODE.getName(),
                CARGO_TYPE.getName(),
                PARENT_ID.getName(),
                ACTIVE.getName(),
                PRODUCT_CLASS.getName(),
                SELECTABLE.getName())
                .as(selectFrom(totalNodes)
                        .where(condition)
                        .union(select(totalNodes.field(ID),
                                totalNodes.field(NAME),
                                totalNodes.field(CODE),
                                coalesce(getField(totalNodesWithRestrictions, CARGO_TYPE),
                                        totalNodes.field(CARGO_TYPE)),
                                totalNodes.field(PARENT_ID),
                                totalNodes.field(ACTIVE),
                                totalNodes.field(PRODUCT_CLASS),
                                totalNodes.field(SELECTABLE))
                                .from(totalNodes)
                                .join(getTable(totalNodesWithRestrictions))
                                    .on(totalNodes.field(PARENT_ID).eq(getField(totalNodesWithRestrictions, ID))))
                )
                .select(ID,
                        NAME,
                        CODE,
                        CARGO_TYPE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS,
                        SELECTABLE)
                .from(getTable(totalNodesWithRestrictions))
                .groupBy(ID, NAME, CODE, CARGO_TYPE, PARENT_ID, ACTIVE, PRODUCT_CLASS, SELECTABLE)
                .asTable(totalNodesWithRestrictions);
    }

    private Table<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>> getFilteredNodesTable(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria,
            Table<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>> nodes) {

        return selectFrom(nodes)
                .where(buildCondition(searchCriteria, nodes))
                .asTable(FILTERED_NODES);
    }

    private SelectJoinStep<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>> getSelectFrom(
            String tableName) {

        return select(getField(tableName, ID),
                getField(tableName, NAME),
                getField(tableName, CODE),
                getField(tableName, CARGO_TYPE),
                getField(tableName, PARENT_ID),
                getField(tableName, ACTIVE),
                getField(tableName, PRODUCT_CLASS),
                getField(tableName, SELECTABLE))
                .from(getTable(tableName));
    }

    private SelectJoinStep<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>> getSelectFrom(
            Table<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>> table) {

        return select(table.field(ID),
                table.field(NAME),
                table.field(CODE),
                table.field(CARGO_TYPE),
                table.field(PARENT_ID),
                table.field(ACTIVE),
                table.field(PRODUCT_CLASS),
                table.field(SELECTABLE))
                .from(table);
    }

    private Condition buildCondition(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria,
            Table<Record8<UUID, String, String, String, UUID, Boolean, Boolean, Boolean>> table) {
        Condition condition = noCondition();

        if (searchCriteria.getCargoType() == CargoType.OIL_PRODUCT && searchCriteria.isNeedToRestriction()) {
            val mtrRestriction = buildUserRestrictionCondition(
                    searchCriteria.getUsername(),
                    table.field(ID),
                    UUID.class,
                    UserRestrictionType.PRODUCT);

            condition = condition.and(mtrRestriction);
        }

        if (hasLength(searchCriteria.getNameTemplate())) {
            String pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(table.field(NAME).likeIgnoreCase(pattern));
        }

        if (hasLength(searchCriteria.getCode())) {
            condition = condition.and(table.field(CODE).equalIgnoreCase(searchCriteria.getCode()));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(table.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.isOnlySelectable()) {
            condition = condition.and(table.field(SELECTABLE).eq(Boolean.TRUE));
        }

        return condition;
    }
}
