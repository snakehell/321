package com.icicall.lukoil.superproject.db.contracts;

import com.icicall.lukoil.superproject.common.contracts.ContractSearchCriteria;
import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;
import org.jooq.impl.DSL;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.noCondition;
import static org.jooq.impl.DSL.select;

class ContractsLatestAdditionalAgreementView {

    protected static final Field<String> MAX_ADDITIONAL_AGREEMENT_NUMBER =
            field("max_additional_agreement_number", String.class);

    protected static Select<? extends Record> buildAdditionalAgreementInfo() {
        val contracts = CONTRACTS.as("additional_agreement_info");

        return select(DSL.max(contracts.ADDITIONAL_AGREEMENT_NUMBER).as(MAX_ADDITIONAL_AGREEMENT_NUMBER))
                .from(contracts)
                .where(contracts.FULL_NUMBER.eq(CONTRACTS.FULL_NUMBER)
                        .and(contracts.DIVISION.eq(CONTRACTS.DIVISION)
                                .or(contracts.DIVISION.isNull().and(CONTRACTS.DIVISION.isNull()))));
    }

    protected static Condition buildAdditionalAgreementCondition(ContractSearchCriteria searchCriteria,
                                                                 Field<String> maxAdditionalAgreementNumber) {
        return searchCriteria.isDisplayLatestAgreement()
                ? CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.eq(maxAdditionalAgreementNumber)
                .or(CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.isNull().and(maxAdditionalAgreementNumber.isNull()))
                : noCondition();
    }
}
