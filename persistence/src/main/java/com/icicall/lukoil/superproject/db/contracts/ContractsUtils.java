package com.icicall.lukoil.superproject.db.contracts;

import com.icicall.lukoil.superproject.db.tables.Contracts;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jooq.Field;

import static org.jooq.impl.DSL.coalesce;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ContractsUtils {

    public static Field<String> getContractNumberField(Field<String> firstContractNumberField,
                                                       Field<String> secondContractNumberField) {

        return coalesce(firstContractNumberField, secondContractNumberField);
    }

    public static Field<String> getContractNumberField(Contracts contracts) {
        return getContractNumberField(contracts.PARENT_CONTRACT_NUMBER, contracts.FULL_NUMBER);
    }
}
