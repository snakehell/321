package com.icicall.lukoil.superproject.application.counterparties;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyReportDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartySearchCriteria;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CounterpartyService {
    Counterparties counterparties;
    CounterpartyMapper mapper;
    CounterpartiesReportQuery counterpartiesReportQuery;

    public Optional<Counterparty> findByCode(String code) {
        return counterparties.findByCode(code);
    }

    public Optional<Counterparty> findByCode(String code,
                                             ExternalEncodingDictionaryBelonging externalEncodingDictionaryBelonging) {
        return counterparties.findByCode(code, externalEncodingDictionaryBelonging);
    }

    public Optional<CounterpartyDto> findDtoByCode(String code) {
        return counterparties.findByCode(code)
                .map(mapper::mapToDto);
    }

    public CounterpartyDto getByCode(String code) {
        return findByCode(code)
                .map(mapper::mapToDto)
                .orElseThrow();
    }

    @Transactional
    public Counterparty save(Counterparty counterparty) {
        return counterparties.add(counterparty);
    }

    @Transactional
    public Counterparty save(CounterpartyDto dto) {
        return counterparties.add(mapper.mapToEntity(dto));
    }

    public CounterpartyDto get(UUID id) {
        return mapper.mapToDto(counterparties.get(id));
    }

    public List<CounterpartyDto> getAll(@NonNull CounterpartySearchCriteria searchCriteria) {
        return counterparties.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }

    public List<CounterpartyReportDto> getReports(@NonNull CounterpartySearchCriteria searchCriteria) {
        return counterpartiesReportQuery.perform(searchCriteria);
    }
}
