package com.icicall.lukoil.superproject.application.currencies;

import com.icicall.lukoil.superproject.common.web.currencies.CurrencyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.currencies.Currency;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CurrencyService {
    Currencies currencies;
    CurrencyMapper mapper;

    public List<CurrencyDto> getAll() {
        return currencies.getAll()
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public Optional<Currency> findByCode(String code) {
        return currencies.findByCode(code);
    }

    public Optional<Currency> findByCode(
            String code, ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        return currencies.findByCode(code, externalEncodingDictionaryBelonging);
    }

    public CurrencyDto getByCode(String code) {
        return findByCode(code)
                .map(mapper::mapToDto)
                .orElseThrow();
    }
}
