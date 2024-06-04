package com.icicall.lukoil.superproject.db.contracts;

import com.icicall.lukoil.superproject.application.contracts.Contracts;
import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import com.icicall.lukoil.superproject.common.contracts.ContractVersion;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.db.utils.QueryUtils;
import com.icicall.lukoil.superproject.domain.main.contracts.Contract;
import com.icicall.lukoil.superproject.domain.main.contracts.ContractPosition;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.Tables.CONTRACT_POSITIONS;
import static com.icicall.lukoil.superproject.db.Tables.COUNTERPARTIES;
import static com.icicall.lukoil.superproject.db.contracts.ContractsLatestAdditionalAgreementView.MAX_ADDITIONAL_AGREEMENT_NUMBER;
import static com.icicall.lukoil.superproject.db.contracts.ContractsLatestAdditionalAgreementView.buildAdditionalAgreementCondition;
import static com.icicall.lukoil.superproject.db.contracts.ContractsLatestAdditionalAgreementView.buildAdditionalAgreementInfo;
import static org.jooq.impl.DSL.boolAnd;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.not;
import static org.jooq.impl.DSL.select;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ContractsImpl implements Contracts {
    Jooq jooq;
    EntityManager entityManager;

    @Override
    public Optional<Contract> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(CONTRACTS)
                .where(CONTRACTS.CODE.eq(code));

        return jooq.fetchOptional(query, Contract.class);
    }

    @Override
    @Transactional
    public Contract add(Contract contract) {
        return entityManager.merge(contract);
    }

    @Override
    public Contract get(UUID id) {
        return entityManager.find(Contract.class, id);
    }

    @Override
    public ContractPosition getPosition(UUID id) {
        return entityManager.find(ContractPosition.class, id);
    }

    @Override
    public Collection<Contract> getAll(@NonNull ContractSearchCriteria searchCriteria) {
        val allPositionDeletedQuery = buildDeletedPositionsStatus(CONTRACTS.ID);
        val additionalAgreementInfo = buildAdditionalAgreementInfo();

        val query = jooq.create()
                .select()
                .from(CONTRACTS)
                .join(COUNTERPARTIES)
                    .on(CONTRACTS.CUSTOMER_ID.eq(COUNTERPARTIES.ID))
                .outerApply(allPositionDeletedQuery)
                .outerApply(additionalAgreementInfo)
                .where(buildCondition(searchCriteria,
                        allPositionDeletedQuery,
                        additionalAgreementInfo.field(MAX_ADDITIONAL_AGREEMENT_NUMBER)));
        return jooq.fetch(query, Contract.class);
    }

    private Condition buildCondition(ContractSearchCriteria searchCriteria,
                                     Select<? extends Record> allPositionDeletedQuery,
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

        if (StringUtils.hasText(searchCriteria.getCustomerCode())) {
            condition = condition.and(COUNTERPARTIES.CODE.eq(searchCriteria.getCustomerCode()));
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

        if (!CollectionUtils.isEmpty(searchCriteria.getTradeDocumentTypes())) {
            List<String> tradeDocumentTypeNames = searchCriteria.getTradeDocumentTypes()
                    .stream()
                    .map(Enum::name)
                    .collect(Collectors.toList());

            condition = condition.and(CONTRACTS.TRADE_DOCUMENT_TYPE.in(tradeDocumentTypeNames));
        }

        if (searchCriteria.getDivision() != null) {
            condition = condition.and(CONTRACTS.DIVISION.eq(searchCriteria.getDivision().name()));
        }

        if (searchCriteria.canBeCreatedConditionByDate()) {
            condition = condition.and(
                    (CONTRACTS.START_DATE.isNull().and(CONTRACTS.END_DATE.isNull()))
                            .or(CONTRACTS.START_DATE.le(searchCriteria.getStartDate()).and(CONTRACTS.END_DATE.isNull()))
                            .or(CONTRACTS.START_DATE.isNull().and(CONTRACTS.END_DATE.ge(searchCriteria.getEndDate())))
                            .or(CONTRACTS.START_DATE.le(searchCriteria.getEndDate())
                                    .and(CONTRACTS.END_DATE.ge(searchCriteria.getStartDate()))));
        }

        if (searchCriteria.isSkipDeleted()) {
            condition = condition.and(not(allPositionDeletedQuery.field("is_all_deleted", Boolean.class)));
        }

        if (ContractVersion.LATEST_AGREEMENT == searchCriteria.getContractVersion()) {
            condition = condition.and(buildAdditionalAgreementCondition(maxAdditionalAgreementNumber));
        }

        if (ContractVersion.MASTER == searchCriteria.getContractVersion()) {
            condition = condition.and(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.isNull());
        }

        return condition;
    }

    private Select<? extends Record> buildDeletedPositionsStatus(Field<UUID> contractId) {
        return select(boolAnd(CONTRACT_POSITIONS.DELETED).as("is_all_deleted"))
                .from(CONTRACT_POSITIONS)
                .where(CONTRACT_POSITIONS.CONTRACT_ID.eq(contractId));
    }
}
