package com.icicall.lukoil.superproject.db.materialtechnicalresources;

import com.icicall.lukoil.superproject.application.materialtechnicalresourcenodes.MaterialTechnicalResourceNodesGetQuery;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeSearchCriteria;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.userrestrictions.UserRestrictionType;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.Record6;
import org.jooq.Row1;
import org.jooq.SelectConditionStep;
import org.jooq.SelectConnectByStep;
import org.jooq.SelectJoinStep;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDocumentType.DICTIONARY;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCE_CLASSES;
import static com.icicall.lukoil.superproject.db.Tables.USER_RESTRICTION_ELEMENTS;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getField;
import static com.icicall.lukoil.superproject.db.utils.QueryUtils.getTable;
import static org.jooq.impl.DSL.cast;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;
import static org.jooq.impl.DSL.selectFrom;
import static org.jooq.impl.DSL.values;
import static org.jooq.impl.DSL.withRecursive;
import static org.springframework.util.StringUtils.hasLength;

@Component
@RequiredArgsConstructor
public class MaterialTechnicalResourceNodesGetQueryImpl implements MaterialTechnicalResourceNodesGetQuery {

    private static final Table<Record1<String>> DICTIONARY_MTR_RESTRICTIONS =
            buildDictionaryMtrRestrictionsTable();
    private static final Field<String> PRODUCT_CODE = field("product_code", String.class);
    private static final Field<UUID> ID = field("id", UUID.class);
    private static final Field<String> NAME = field("name", String.class);
    private static final Field<String> CODE = field("code", String.class);
    private static final Field<UUID> PARENT_ID = field("parentId", UUID.class);
    private static final Field<Boolean> ACTIVE = field("active", Boolean.class);
    private static final Field<Boolean> PRODUCT_CLASS = field("product_class", Boolean.class);
    private static final String FILTERED_NODES_WITH_CHILDREN = "filtered_nodes_with_children";
    private static final String FILTERED_NODES = "filtered_nodes";
    private static final String LEAF_PRODUCTS = "leaf_products";
    private static final String RESULTS = "results";
    private static final String FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN =
            "filtered_nodes_where_only_leaf_product_children";

    private final Jooq jooq;

    @SuppressWarnings({"unchecked"})
    private static Table<Record1<String>> buildDictionaryMtrRestrictionsTable() {
        var mtrRestrictions = List.of("602010000000000", "602050100000000", "602050200000000");

        return select(PRODUCT_CODE)
                .from(values(mtrRestrictions
                        .stream()
                        .map(DSL::row)
                        .toArray(Row1[]::new))
                        .as("dictionary_mtr_restrictions_table", "product_code"))
                .asTable("dictionary_mtr_restrictions_table");
    }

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
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName())
                .as(getSelectFrom(filteredNodesTable)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS))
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
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName())
                .as(getSelectFrom(FILTERED_NODES_WITH_CHILDREN)
                        .where(getField(FILTERED_NODES_WITH_CHILDREN, PRODUCT_CLASS).isFalse()))
                .with(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN,
                        ID.getName(),
                        NAME.getName(),
                        CODE.getName(),
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName())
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
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName())
                .as(getSelectFrom(FILTERED_NODES_WHERE_ONLY_LEAF_PRODUCT_CHILDREN)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS))
                                .from(totalNodesTable)
                                .join(getTable(RESULTS))
                                .on(totalNodesTable.field(ID)
                                        .eq(getField(RESULTS, PARENT_ID)))
                        )
                )
                .select(ID,
                        NAME,
                        CODE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS)
                .from(getTable(RESULTS))
                .groupBy(ID, NAME, CODE, PARENT_ID, ACTIVE, PRODUCT_CLASS)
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
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName())
                .as(getSelectFrom(filteredNodesTable)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS))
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
                        PARENT_ID.getName(),
                        ACTIVE.getName(),
                        PRODUCT_CLASS.getName())
                .as(getSelectFrom(FILTERED_NODES_WITH_CHILDREN)
                        .union(select(totalNodesTable.field(ID),
                                totalNodesTable.field(NAME),
                                totalNodesTable.field(CODE),
                                totalNodesTable.field(PARENT_ID),
                                totalNodesTable.field(ACTIVE),
                                totalNodesTable.field(PRODUCT_CLASS))
                                .from(totalNodesTable)
                                .join(getTable(RESULTS))
                                .on(totalNodesTable.field(ID)
                                        .eq(getField(RESULTS, PARENT_ID)))
                        )
                )
                .select(ID,
                        NAME,
                        CODE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS)
                .from(getTable(RESULTS))
                .groupBy(ID, NAME, CODE, PARENT_ID, ACTIVE, PRODUCT_CLASS)
                .fetchInto(MaterialTechnicalResourceNodeDto.class);
    }

    private Table<Record6<UUID, String, String, UUID, Boolean, Boolean>> getTotalNodesWithRestrictionsTable(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {

        var parentProductClasses = MATERIAL_TECHNICAL_RESOURCE_CLASSES.as("parent_product_classes");

        var totalNodes = select(MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(ID),
                MATERIAL_TECHNICAL_RESOURCE_CLASSES.NAME.as(NAME),
                MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE.as(CODE),
                parentProductClasses.ID.as(PARENT_ID),
                cast(true, Boolean.class).as(ACTIVE),
                cast(true, Boolean.class).as(PRODUCT_CLASS))
                .from(MATERIAL_TECHNICAL_RESOURCE_CLASSES)
                .leftJoin(parentProductClasses)
                .on(MATERIAL_TECHNICAL_RESOURCE_CLASSES.PARENT_CODE.eq(parentProductClasses.CODE))
                .union(select(MATERIAL_TECHNICAL_RESOURCES.ID.as(ID),
                        MATERIAL_TECHNICAL_RESOURCES.NAME.as(NAME),
                        MATERIAL_TECHNICAL_RESOURCES.CODE.as(CODE),
                        MATERIAL_TECHNICAL_RESOURCE_CLASSES.ID.as(PARENT_ID),
                        MATERIAL_TECHNICAL_RESOURCES.ACTIVE.as(ACTIVE),
                        cast(false, Boolean.class).as(PRODUCT_CLASS))
                        .from(MATERIAL_TECHNICAL_RESOURCES)
                        .join(MATERIAL_TECHNICAL_RESOURCE_CLASSES).on(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE
                                .eq(MATERIAL_TECHNICAL_RESOURCE_CLASSES.CODE))
                ).asTable("total_nodes");

        String totalNodesWithRestrictions = "total_nodes_with_restrictions";

        var availableProductClassesCodes = getAvailableProductClasses(searchCriteria);

        return withRecursive(totalNodesWithRestrictions,
                ID.getName(),
                NAME.getName(),
                CODE.getName(),
                PARENT_ID.getName(),
                ACTIVE.getName(),
                PRODUCT_CLASS.getName())
                .as(selectFrom(totalNodes)
                        .where(totalNodes.field(PRODUCT_CLASS).isTrue())
                        .and(totalNodes.field(CODE).in(availableProductClassesCodes))
                        .union(getSelectFrom(totalNodes)
                                .join(getTable(totalNodesWithRestrictions))
                                .on(totalNodes.field(PARENT_ID).eq(getField(totalNodesWithRestrictions, ID))))
                )
                .select(ID,
                        NAME,
                        CODE,
                        PARENT_ID,
                        ACTIVE,
                        PRODUCT_CLASS)
                .from(getTable(totalNodesWithRestrictions))
                .groupBy(ID, NAME, CODE, PARENT_ID, ACTIVE, PRODUCT_CLASS)
                .asTable(totalNodesWithRestrictions);
    }

    private SelectConnectByStep<Record1<String>> getAvailableProductClasses(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        return searchCriteria.getDocumentType() == DICTIONARY
                ? getSelectFromDictionaryMtrRestrictions()
                : getSelectFromUserRestrictionElements(searchCriteria);
    }

    private SelectJoinStep<Record1<String>> getSelectFromDictionaryMtrRestrictions() {
        return select(PRODUCT_CODE)
                .from(DICTIONARY_MTR_RESTRICTIONS);
    }

    private SelectConditionStep<Record1<String>> getSelectFromUserRestrictionElements(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria) {
        return select(USER_RESTRICTION_ELEMENTS.VALUE)
                .from(USER_RESTRICTION_ELEMENTS)
                .where(USER_RESTRICTION_ELEMENTS.USERNAME.eq(searchCriteria.getUsername()))
                .and(USER_RESTRICTION_ELEMENTS.TYPE.eq(UserRestrictionType.PRODUCT_CLASS.name()));
    }

    private Table<Record6<UUID, String, String, UUID, Boolean, Boolean>> getFilteredNodesTable(
            MaterialTechnicalResourceNodeSearchCriteria searchCriteria,
            Table<Record6<UUID, String, String, UUID, Boolean, Boolean>> nodes) {

        return selectFrom(nodes)
                .where(buildCondition(searchCriteria, nodes))
                .asTable(FILTERED_NODES);
    }

    private SelectJoinStep<Record6<UUID, String, String, UUID, Boolean, Boolean>> getSelectFrom(String tableName) {
        return select(getField(tableName, ID),
                getField(tableName, NAME),
                getField(tableName, CODE),
                getField(tableName, PARENT_ID),
                getField(tableName, ACTIVE),
                getField(tableName, PRODUCT_CLASS))
                .from(getTable(tableName));
    }

    private SelectJoinStep<Record6<UUID, String, String, UUID, Boolean, Boolean>> getSelectFrom(
            Table<Record6<UUID, String, String, UUID, Boolean, Boolean>> table) {

        return select(table.field(ID),
                table.field(NAME),
                table.field(CODE),
                table.field(PARENT_ID),
                table.field(ACTIVE),
                table.field(PRODUCT_CLASS))
                .from(table);
    }

    private Condition buildCondition(MaterialTechnicalResourceNodeSearchCriteria searchCriteria,
                                     Table<Record6<UUID, String, String, UUID, Boolean, Boolean>> table) {
        Condition condition = noCondition();

        if (hasLength(searchCriteria.getNameTemplate())) {
            String pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNameTemplate());
            condition = condition.and(table.field(NAME).likeIgnoreCase(pattern));
        }

        if (hasLength(searchCriteria.getCode())) {
            condition = condition.and(table.field(CODE).equalIgnoreCase(searchCriteria.getCode()));
        }

        return condition;
    }
}
