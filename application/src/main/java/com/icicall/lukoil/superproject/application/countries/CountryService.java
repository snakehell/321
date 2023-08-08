package com.icicall.lukoil.superproject.application.countries;

import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.countries.CountrySearchCriteria;
import com.icicall.lukoil.superproject.domain.main.countries.Country;
import lombok.AccessLevel;
import lombok.NonNull;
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
public class CountryService {
    Countries countries;
    CountryMapper mapper;

    public Optional<Country> findByCode(String code) {
        return countries.findByCode(code);
    }

    public List<CountryDto> getAll(@NonNull CountrySearchCriteria searchCriteria) {
        return countries.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }
}
