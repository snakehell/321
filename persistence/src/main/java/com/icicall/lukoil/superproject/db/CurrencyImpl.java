package com.icicall.lukoil.superproject.db;

import com.icicall.lukoil.superproject.application.currencies.Currencies;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.icicall.lukoil.superproject.db.Tables.CURRENCIES;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CurrencyImpl implements Currencies {
    Jooq jooq;


    @Override
    public List<Currency> getAll() {
        val query = jooq.create()
                .select()
                .from(CURRENCIES);
        return jooq.fetch(query, Currency.class);
    }

    @Override
    public Optional<Currency> findByCode(String code) {
        val query = jooq.create()
                .selectFrom(CURRENCIES)
                .where(CURRENCIES.CODE.eq(code));

        return jooq.fetchOptional(query, Currency.class);
    }
}
