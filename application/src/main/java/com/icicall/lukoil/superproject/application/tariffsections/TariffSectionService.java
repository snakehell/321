package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.application.tariffs.TariffsReportQuery;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffReportSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionService {

    TariffsReportQuery tariffsReportQuery;
    TariffSections tariffSections;
    TariffSectionMapper mapper;

    public List<TariffSectionDto> getForChooser(@NonNull TariffSectionSearchCriteria searchCriteria) {
        return tariffSections.getForChooser(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<TariffReportDto> getReports(@NonNull TariffReportSearchCriteria searchCriteria) {
        return tariffsReportQuery.perform(searchCriteria);
    }

    public TariffSectionDto get(UUID id) {
        return mapper.mapToDto(tariffSections.get(id));
    }

    @Transactional
    public TariffSection save(TariffSectionDto dto) {
        TariffSection tariffSection = mapper.mapToEntity(dto);
        return tariffSections.add(tariffSection);
    }

    @Transactional
    public TariffSection save(TariffSection tariffSection) {
        return tariffSections.add(tariffSection);
    }

    public Optional<TariffSection> findByCode(String code) {
        return tariffSections.findByCode(code);
    }
}
