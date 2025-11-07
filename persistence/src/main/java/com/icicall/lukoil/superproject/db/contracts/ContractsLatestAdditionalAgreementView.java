package com.icicall.lukoil.superproject.db.contracts;

import lombok.val;
import org.jooq.Condition;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.Select;

import static com.icicall.lukoil.superproject.db.Tables.CONTRACTS;
import static com.icicall.lukoil.superproject.db.contracts.ContractsUtils.getContractNumberField;
import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.select;

class ContractsLatestAdditionalAgreementView {

    protected static final Field<String> MAX_ADDITIONAL_AGREEMENT_NUMBER =
            field("max_additional_agreement_number", String.class);

    protected static Select<? extends Record> buildAdditionalAgreementInfo() {
        val contracts = CONTRACTS.as("additional_agreement_info");

        Field<String> mainContractNumberField = getContractNumberField(CONTRACTS);
        Field<String> subqueryContractNumberField = getContractNumberField(contracts);

        return select(max(contracts.ADDITIONAL_AGREEMENT_NUMBER).as(MAX_ADDITIONAL_AGREEMENT_NUMBER))
                .from(contracts)
                .where(subqueryContractNumberField.eq(mainContractNumberField)
                        .and(contracts.DIVISION.isNotDistinctFrom(CONTRACTS.DIVISION)));
    }

    protected static Condition buildAdditionalAgreementCondition(Field<String> maxAdditionalAgreementNumber) {
        return CONTRACTS.ADDITIONAL_AGREEMENT_NUMBER.isNotDistinctFrom(maxAdditionalAgreementNumber);
    }
}
