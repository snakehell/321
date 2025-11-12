package com.icicall.lukoil.superproject.db.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodesGetQuery;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.tables.UserRestrictionElements;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.settings.ProjectSetting;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.jooq.CommonTableExpression;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record9;
import org.jooq.SelectJoinStep;
import org.jooq.SelectOnConditionStep;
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
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectFrom;
import static org.springframework.util.StringUtils.hasLength;

@Component
@RequiredArgsConstructor
public class MaterialTechnicalResourceNodesGetQueryImpl implements MaterialTechnicalResourceNodesGetQuery {
    private static final Field<UUID> ID = field("id", UUID.class);
    private static final Field<String> NAME = field("name", String.class);
    private static final Field<String> ENGLISH_NAME = field("english_name", String.class);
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
    private static final String TOTAL_NODES_WITH_RESTRICTIONS = "total_nodes_with_restrictions_cte";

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
        val restrictedTotalNodes = getTotalNodesWithRestrictions(searchCriteria);
        val totalNodesTable = getTotalNodesWithRestrictionsTable();
        val filteredNodesTable = getFilteredNodesTable(searchCriteria, totalNodesTable);

        return jooq.create()
                .withRecursive(restrictedTotalNodes)
                .with(FILTERED_NODES_WITH_CHILDREN,
                        ID.getName(),
                        NAME.getName(),
                        ENGLISH_NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(filteredNodesTable)
                        .union(select(totalNodesTable.field(ID),
                                    totalNodesTable.field(NAME),
                                    totalNodesTable.field(ENGLISH_NAME),
                                    totalNodesTable.field(CODE),
                                    totalNodesTable.field(CARGO_TYPE),
                                    totalNodesTable.field(PARENT_ID),
                                    totalNodesTable.field(ACTIVE),
                                    totalNodesTable.field(PRODUCT_CLASS),
                                    totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(FILTERED_NODES_WITH_CHILDREN))
                                    .on(totalNodesTable.field(PARENT_ID)
                                            .eq(getField(FILTERED_NODES_WITH_CHILDREN, ID)))))
                .with(LEAF_PRODUCTS,
                        ID.getName(),
                        NAME.getName(),
                        ENGLISH_NAME.getName(),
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
                        ENGLISH_NAME.getName(),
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
                                            .eq(getField(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN, PARENT_ID)))))
                .with(RESULTS,
                        ID.getName(),
                        NAME.getName(),
                        ENGLISH_NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN)
                        .union(select(totalNodesTable.field(ID),
                                    totalNodesTable.field(NAME),
                                    totalNodesTable.field(ENGLISH_NAME),
                                    totalNodesTable.field(CODE),
                                    totalNodesTable.field(CARGO_TYPE),
                                    totalNodesTable.field(PARENT_ID),
                                    totalNodesTable.field(ACTIVE),
                                    totalNodesTable.field(PRODUCT_CLASS),
                                    totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(RESULTS))
                                    .on(totalNodesTable.field(ID).eq(getField(RESULTS, PARENT_ID)))))
                .select(ID,
                        NAME,
                        ENGLISH_NAME,
                        CODE,
                        CARGO_TYPE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS,
                        SELECTABLE)
                .from(getTable(RESULTS))
                .groupBy(ID, NAME, ENGLISH_NAME, CODE, CARGO_TYPE, PARENT_ID, ACTIVE, PRODUCT_CLASS, SELECTABLE)
                .fetchInto(MaterialTechnicalResourceNodeDto.class);
    }

    private List<MaterialTechnicalResourceNodeDto> getAllFilteredNodes(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        val restrictedTotalNodes = getTotalNodesWithRestrictions(searchCriteria);

        var totalNodesTable = getTotalNodesWithRestrictionsTable();
        var filteredNodesTable = getFilteredNodesTable(searchCriteria, totalNodesTable);

        return jooq.create()
                .withRecursive(restrictedTotalNodes)
                .with(FILTERED_NODES_WITH_CHILDREN,
                        ID.getName(),
                        NAME.getName(),
                        ENGLISH_NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(filteredNodesTable)
                        .union(select(totalNodesTable.field(ID),
                                    totalNodesTable.field(NAME),
                                    totalNodesTable.field(ENGLISH_NAME),
                                    totalNodesTable.field(CODE),
                                    totalNodesTable.field(CARGO_TYPE),
                                    totalNodesTable.field(PARENT_ID),
                                    totalNodesTable.field(ACTIVE),
                                    totalNodesTable.field(PRODUCT_CLASS),
                                    totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(FILTERED_NODES_WITH_CHILDREN))
                                    .on(totalNodesTable.field(PARENT_ID)
                                            .eq(getField(FILTERED_NODES_WITH_CHILDREN, ID)))))
                .with(RESULTS,
                        ID.getName(),
                        NAME.getName(),
                        ENGLISH_NAME.getName(),
                        CODE.getName(),
                        CARGO_TYPE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName(),
                        SELECTABLE.getName())
                .as(getSelectFrom(FILTERED_NODES_WITH_CHILDREN)
                        .union(select(totalNodesTable.field(ID),
                                    totalNodesTable.field(NAME),
                                    totalNodesTable.field(ENGLISH_NAME),
                                    totalNodesTable.field(CODE),
                                    totalNodesTable.field(CARGO_TYPE),
                                    totalNodesTable.field(PARENT_ID),
                                    totalNodesTable.field(ACTIVE),
                                    totalNodesTable.field(PRODUCT_CLASS),
                                    totalNodesTable.field(SELECTABLE))
                                .from(totalNodesTable)
                                .join(getTable(RESULTS))
                                    .on(totalNodesTable.field(ID).eq(getField(RESULTS, PARENT_ID)))))
                .select(ID,
                        NAME,
                        ENGLISH_NAME,
                        CODE,
                        CARGO_TYPE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS)
                .from(getTable(RESULTS))
                .groupBy(ID, NAME, ENGLISH_NAME, CODE, CARGO_TYPE, PARENT_ID, ACTIVE, PRODUCT_CLASS)
                .fetchInto(MaterialTechnicalResourceNodeDto.class);
    }


    private CommonTableExpression<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>>
            getTotalNodesWithRestrictions(MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {

        Condition productClassesCondition = noCondition();

        if (searchCriteria.getDocumentType() == DICTIONARY) {
            productClassesCondition = productClassesCondition.and(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.in(
                    select(PROJECT_SETTINGS.VALUE).from(PROJECT_SETTINGS)
                            .where(PROJECT_SETTINGS.TYPE.eq(ProjectSetting.Type.ROOT_MTR_CLASS.name()))));
        }
        val productClasses = buildProductClasses(
                searchCriteria.getDocumentType() != DICTIONARY, searchCriteria.getUsername())
                .where(productClassesCondition);

        var totalNodes = buildProductClasses()
                .unionAll(select(MATERIAL_TECHNICAL_RESOURCES.ID.as(ID),
                            MATERIAL_TECHNICAL_RESOURCES.NAME.as(NAME),
                            MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME.as(ENGLISH_NAME),
                            MATERIAL_TECHNICAL_RESOURCES.CODE.as(CODE),
                            castNull(String.class).as(CARGO_TYPE),
                            MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(PARENT_ID),
                            MATERIAL_TECHNICAL_RESOURCES.ACTIVE.as(ACTIVE),
                            cast(false, Boolean.class).as(PRODUCT_CLASS),
                            MATERIAL_TECHNICAL_RESOURCES.SELECTABLE.as(SELECTABLE))
                        .from(MATERIAL_TECHNICAL_RESOURCES)
                        .join(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                            .on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE
                                    .eq(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE)))
                .asTable("total_nodes");

        Field<String> cargoTypeField = coalesce(totalNodes.field(CARGO_TYPE),
                getField(TOTAL_NODES_WITH_RESTRICTIONS, CARGO_TYPE));

        var totalNodesWithRestrictions = select(totalNodes.field(ID),
                            totalNodes.field(NAME),
                            totalNodes.field(ENGLISH_NAME),
                            totalNodes.field(CODE),
                            cargoTypeField.as(CARGO_TYPE),
                            totalNodes.field(PARENT_ID),
                            totalNodes.field(ACTIVE),
                            totalNodes.field(PRODUCT_CLASS),
                            totalNodes.field(SELECTABLE))
                        .from(totalNodes)
                        .join(getTable(TOTAL_NODES_WITH_RESTRICTIONS))
                            .on(totalNodes.field(PARENT_ID).eq(getField(TOTAL_NODES_WITH_RESTRICTIONS, ID)));

        if (searchCriteria.getDocumentType() != DICTIONARY) {
            totalNodesWithRestrictions = totalNodesWithRestrictions.join(USER_RESTRICTION_ELEMENTS)
                    .on(buildUserCargoTypeRestrictionCondition(USER_RESTRICTION_ELEMENTS,
                            searchCriteria.getUsername(),
                            cargoTypeField));
        }

        return name(TOTAL_NODES_WITH_RESTRICTIONS)
                .as(productClasses.union(totalNodesWithRestrictions));
    }

    private SelectOnConditionStep<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>>
            buildProductClasses() {
        return buildProductClasses(false, null);
    }

    private SelectOnConditionStep<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>>
            buildProductClasses(boolean restrictByUserCargoTypes, String username) {
        val parentProductClasses = MATERIAL_TECHNICAL_RESOURCE_CLASSES.as("parent_product_classes");
        val cargoTypesSettings = PROJECT_SETTINGS.as("cargo_types_settings");

        val query =  select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(ID),
                MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME.as(NAME),
                castNull(String.class).as(ENGLISH_NAME),
                MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.as(CODE),
                cargoTypesSettings.NAME.as(CARGO_TYPE),
                parentProductClasses.ID.as(PARENT_ID),
                cast(true, Boolean.class).as(ACTIVE),
                cast(true, Boolean.class).as(PRODUCT_CLASS),
                cast(false, Boolean.class).as(SELECTABLE))
                .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                .leftJoin(parentProductClasses)
                    .on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.eq(parentProductClasses.CODE))
                .leftJoin(cargoTypesSettings)
                    .on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.eq(cargoTypesSettings.VALUE)
                            .and(cargoTypesSettings.TYPE.eq(ProjectSetting.Type.CARGO_TYPE.name())));

        if (restrictByUserCargoTypes) {
            return query.join(USER_RESTRICTION_ELEMENTS)
                    .on(buildUserCargoTypeRestrictionCondition(USER_RESTRICTION_ELEMENTS,
                            username,
                            cargoTypesSettings.NAME));
        }
        return query;
    }

    private Condition buildUserCargoTypeRestrictionCondition(UserRestrictionElements userRestrictionElements,
                                                             String username,
                                                             Field<String> cargoType) {
        return userRestrictionElements.USERNAME.eq(username)
                .and(userRestrictionElements.TYPE.eq(UserRestrictionType.CARGO_TYPE.name()))
                .and(userRestrictionElements.VALUE.eq(cargoType));
    }

    private Table<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>>
            getTotalNodesWithRestrictionsTable() {
        String totalNodesWithRestrictions = "total_nodes_with_restrictions";

        return select(ID,
                    NAME,
                    ENGLISH_NAME,
                    CODE,
                    CARGO_TYPE,
                    PARENT_ID,
                    ACTIVE,
                    PRODUCT_CLASS,
                    SELECTABLE)
                .from(getTable(TOTAL_NODES_WITH_RESTRICTIONS))
                .groupBy(ID, NAME, ENGLISH_NAME, CODE, CARGO_TYPE, PARENT_ID, ACTIVE, PRODUCT_CLASS, SELECTABLE)
                .asTable(totalNodesWithRestrictions);
    }

    private Table<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>> getFilteredNodesTable(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria,
            Table<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>> nodes) {

        return selectFrom(nodes)
                .where(buildCondition(searchCriteria, nodes))
                .asTable(FILTERED_NODES);
    }

    private SelectJoinStep<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>>
            getSelectFrom(String tableName) {

        return select(getField(tableName, ID),
                getField(tableName, NAME),
                getField(tableName, ENGLISH_NAME),
                getField(tableName, CODE),
                getField(tableName, CARGO_TYPE),
                getField(tableName, PARENT_ID),
                getField(tableName, ACTIVE),
                getField(tableName, PRODUCT_CLASS),
                getField(tableName, SELECTABLE))
                .from(getTable(tableName));
    }

    private SelectJoinStep<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>>
            getSelectFrom(Table<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>> table) {

        return select(table.field(ID),
                table.field(NAME),
                table.field(ENGLISH_NAME),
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
            Table<Record9<UUID, String, String, String, String, UUID, Boolean, Boolean, Boolean>> table) {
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
