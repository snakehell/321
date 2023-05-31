package com.icicall.lukoil.superproject.db.transportationorders.paymenttypes;

import com.icicall.lukoil.superproject.application.transportationorders.paymenttypes.PaymentTypes;
import com.icicall.lukoil.superproject.db.Jooq;
import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.PAYMENT_TYPES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PaymentTypesImpl implements PaymentTypes {
    Jooq jooq;

    @Override
    public Optional<PaymentType> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(PAYMENT_TYPES)
                .where(PAYMENT_TYPES.CODE.equalIgnoreCase(code));

        return jooq.fetchOptional(query, PaymentType.class);
    }

}
