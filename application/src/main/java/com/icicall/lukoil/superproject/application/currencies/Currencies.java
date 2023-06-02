package com.icicall.lukoil.superproject.application.currencies;

import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;

import java.util.List;
import java.util.Optional;

public interface Currencies {

    List<Currency> getAll();

    Optional<Currency> findByCode(String code);

    Optional<Currency> findByCode(String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging);
}
