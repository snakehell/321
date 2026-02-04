package com.icicall.lukoil.superproject.db.contracts;

import com.icicall.lukoil.superproject.application.contracts.ContractDataQuery;
import com.icicall.lukoil.superproject.common.contracts.ContractDataDto;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractVersion;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresources.MaterialTechnicalResourceDto;
import com.icicall.lukoil.superproject.common.web.supplydirections.SupplyDirectionDto;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Table;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACT_POSITION_INCOTERMS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.Tables.MATERIAL_TECHNICAL_RESOURCES;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_CONDITIONS;
import static com.icicall.lukoil.superproject.db.Tables.SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.contracts.ContractsLatestAdditionalAgreementView.MAX_ADDITIONAL_AGREEMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.contracts.ContractsLatestAdditionalAgreementView.buildAdditionalAgreementCondition;
import static com.icicall.lukoil.superproject.db.contracts.ContractsLatestAdditionalAgreementView.buildAdditionalAgreementInfo;
import static com.icicall.lukoil.superproject.db.tables.SalesPlacesSupplyDirections.SALES_PLACES_SUPPLY_DIRECTIONS;
import static com.icicall.lukoil.superproject.db.views.CargoTypeRestrictionsViews.getAvailableMtrClassesExpression;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CARGO_TYPE;
import static com.icicall.lukoil.superproject.db.views.JooqFields.CODE;
import static org.jooq.impl.DSL.exists;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.selectOne;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractDataQueryImpl implements ContractDataQuery {

    Jooq jooq;

    @Override
    public List<ContractDataDto> perform(ContractSearchCriteria searchCriteria) {
        val availableMtrClasses = getAvailableMtrClassesExpression(searchCriteria.getUsername());
        val additionalAgreementInfo = buildAdditionalAgreementInfo();

        return jooq.create()
                .withRecursive(availableMtrClasses)
                .select(
                        CONTRACTS.ID,
                        CONTRACTS.REGISTRY_NUMBER,
                        CONTRACTS.FULL_NUMBER,
                        CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER,
                        CONTRACTS.PARENT_CONTRACT_NUMBER,
                        CONTRACT_POSITIONS.ID,
                        COUNTERPARTIES.ID,
                        COUNTERPARTIES.NAME,
                        COUNTERPARTIES.ENGLISH_NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ID,
                        MATERIAL_TECHNICAL_RESOURCES.NAME,
                        MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME,
                        SUPPLY_CONDITIONS.ID,
                        SUPPLY_CONDITIONS.NAME,
                        SUPPLY_DIRECTIONS.ID,
                        SUPPLY_DIRECTIONS.NAME,
                        SUPPLY_DIRECTIONS.ENGLISH_NAME,
                        CONTRACTS.START_DATE,
                        CONTRACTS.END_DATE
                )
                .from(CONTRACT_POSITIONS)
                .join(CONTRACTS)
                    .on(CONTRACTS.ID.eq(CONTRACT_POSITIONS.CONTRACT_ID))
                .join(COUNTERPARTIES)
                    .on(COUNTERPARTIES.ID.eq(CONTRACTS.CUSTOMER_ID))
                .leftJoin(MATERIAL_TECHNICAL_RESOURCES)
                    .on(MATERIAL_TECHNICAL_RESOURCES.ID.eq(CONTRACT_POSITIONS.MATERIAL_ID))
                .leftJoin(availableMtrClasses)
                    .on(availableMtrClasses.field(CODE).eq(MATERIAL_TECHNICAL_RESOURCES.MATERIAL_CLASS_CODE))
                .leftJoin(CONTRACT_POSITION_INCOTERMS)
                    .on(CONTRACT_POSITION_INCOTERMS.CONTRACT_POSITION_ID.eq(CONTRACT_POSITIONS.ID))
                .leftJoin(SUPPLY_CONDITIONS)
                    .on(SUPPLY_CONDITIONS.ID.eq(CONTRACT_POSITION_INCOTERMS.SUPPLY_CONDITION_ID))
                .leftJoin(SUPPLY_DIRECTIONS)
                    .on(SUPPLY_DIRECTIONS.ID.eq(CONTRACT_POSITION_INCOTERMS.SUPPLY_DIRECTION_ID))
                .outerApply(additionalAgreementInfo)
                .where(buildCondition(searchCriteria,
                        availableMtrClasses,
                        additionalAgreementInfo.field(MAX_ADDITIONAL_AGREEMENT_NUMBER)))
                .orderBy(CONTRACTS.FULL_NUMBER.desc(), CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.desc())
                .fetch(r -> {

                    val materialId = r.get(MATERIAL_TECHNICAL_RESOURCES.ID);
                    val supplyDirectionId = r.get(SUPPLY_DIRECTIONS.ID);

                    val material = materialId != null
                            ? MaterialTechnicalResourceDto.builder()
                                    .id(materialId)
                                    .name(r.get(MATERIAL_TECHNICAL_RESOURCES.NAME))
                                    .englishName(r.get(MATERIAL_TECHNICAL_RESOURCES.ENGLISH_NAME))
                                    .build()
                            : null;

                    val supplyDirection = supplyDirectionId != null
                            ? SupplyDirectionDto.builder()
                                    .id(supplyDirectionId)
                                    .name(r.get(SUPPLY_DIRECTIONS.NAME))
                                    .englishName(r.get(SUPPLY_DIRECTIONS.ENGLISH_NAME))
                                    .build()
                            : null;

                    return ContractDataDto.builder()
                            .contractId(r.get(CONTRACTS.ID))
                            .registryNumber(r.get(CONTRACTS.REGISTRY_NUMBER))
                            .fullNumber(r.get(CONTRACTS.FULL_NUMBER))
                            .additionalAgreementNumber(r.get(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER))
                            .parentContractNumber(r.get(CONTRACTS.PARENT_CONTRACT_NUMBER))
                            .contractPositionId(r.get(CONTRACT_POSITIONS.ID))
                            .customer(CounterpartyDto.builder()
                                    .id(r.get(COUNTERPARTIES.ID))
                                    .name(r.get(COUNTERPARTIES.NAME))
                                    .englishName(r.get(COUNTERPARTIES.ENGLISH_NAME))
                                    .build())
                            .material(material)
                            .supplyConditionId(r.get(SUPPLY_CONDITIONS.ID))
                            .supplyConditionName(r.get(SUPPLY_CONDITIONS.NAME))
                            .supplyDirection(supplyDirection)
                            .startDate(r.get(CONTRACTS.START_DATE))
                            .endDate(r.get(CONTRACTS.END_DATE))
                            .build();
                });
    }

    private Condition buildCondition(ContractSearchCriteria searchCriteria,
                                     Table<? extends Record> availableMtrClasses,
                                     Field<String> maxAdditionalAgreementNumber) {
        Condition condition = noCondition();

        if (StringUtils.hasText(searchCriteria.getNumberTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getNumberTemplate());
            condition = condition.and(CONTRACTS.CODE.likeIgnoreCase(pattern)
                    .or(CONTRACTS.REGISTRY_NUMBER.likeIgnoreCase(pattern))
                    .or(CONTRACTS.FULL_NUMBER.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getCustomerId() != null) {
            condition = condition.and(COUNTERPARTIES.ID.eq(searchCriteria.getCustomerId()));
        }

        if (StringUtils.hasText(searchCriteria.getCustomerNameTemplate())) {
            val pattern = QueryUtils.getPatternToLikeCondition(searchCriteria.getCustomerNameTemplate());
            condition = condition.and(COUNTERPARTIES.NAME.likeIgnoreCase(pattern)
                    .or(COUNTERPARTIES.FULL_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.SHORT_NAME.likeIgnoreCase(pattern))
                    .or(COUNTERPARTIES.ENGLISH_NAME.likeIgnoreCase(pattern)));
        }

        if (searchCriteria.getContractType() != null) {
            condition = condition.and(CONTRACTS.TYPE.eq(searchCriteria.getContractType().name()));
        }

        if (searchCriteria.getExcludeDivision() != null) {
            condition = condition.and(CONTRACTS.DIVISION.notEqual(searchCriteria.getExcludeDivision().name()));
        }

        if (searchCriteria.getDivision() != null) {
            condition = condition.and(CONTRACTS.DIVISION.eq(searchCriteria.getDivision().name()));
        }

        if (!CollectionUtils.isEmpty(searchCriteria.getTradeDocumentTypes())) {
            List<String> tradeDocumentTypeNames = searchCriteria.getTradeDocumentTypes()
                    .stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(CONTRACTS.TRADE_DOCUMENT_TYPE.in(tradeDocumentTypeNames));
        }

        if (searchCriteria.getCargoType() != null) {
            condition = condition.and(availableMtrClasses.field(CARGO_TYPE).eq(searchCriteria.getCargoType().name()));
        }

        if (searchCriteria.isSkipDeleted()) {
            condition = condition.and(CONTRACT_POSITIONS.DELETED.isFalse());
        }

        if (searchCriteria.canBeCreatedConditionByDate()) {
            condition = condition.and(
                    (CONTRACTS.START_DATE.isNull().and(CONTRACTS.END_DATE.isNull()))
                            .or(CONTRACTS.START_DATE.le(searchCriteria.getStartDate()).and(CONTRACTS.END_DATE.isNull()))
                            .or(CONTRACTS.START_DATE.isNull().and(CONTRACTS.END_DATE.ge(searchCriteria.getEndDate())))
                            .or(CONTRACTS.START_DATE.le(searchCriteria.getEndDate())
                                    .and(CONTRACTS.END_DATE.ge(searchCriteria.getStartDate()))));
        }

        if (searchCriteria.isSearchBySupplyDirection()) {
            condition = condition.and(exists(selectOne()
                    .from(SALES_PLACES_SUPPLY_DIRECTIONS)
                    .where(SALES_PLACES_SUPPLY_DIRECTIONS.SUPPLY_DIRECTION_ID
                            .eq(CONTRACT_POSITION_INCOTERMS.SUPPLY_DIRECTION_ID)
                                .and(SALES_PLACES_SUPPLY_DIRECTIONS.SALES_PLACE_ID
                                        .eq(searchCriteria.getSalesPlaceId())))));
        }

        if (ContractVersion.LATEST_AGREEMENT == searchCriteria.getContractVersion()) {
            condition = condition.and(buildAdditionalAgreementCondition(maxAdditionalAgreementNumber));
        }

        if (ContractVersion.MASTER == searchCriteria.getContractVersion()) {
            condition = condition.and(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.isNull());
        }

        String preferredMtrCode = searchCriteria.getPreferredMtrCode();
        if (StringUtils.hasText(preferredMtrCode)) {
            condition = condition.and(MATERIAL_TECHNICAL_RESOURCES.CODE.eq(preferredMtrCode));
        }

        return condition;
    }
}
