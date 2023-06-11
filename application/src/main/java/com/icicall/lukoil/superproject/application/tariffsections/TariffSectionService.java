package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionService {

    TariffSections tariffSections;
    TariffSectionMapper mapper;

    public List<TariffSectionDto> getForChooser(@NonNull TariffSectionSearchCriteria searchCriteria) {
        return tariffSections.getForChooser(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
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

    public List<TariffDto> getTariffsFilteredByDate(TariffSectionDto tariffSection,
                                                    LocalDate date) {
        var groupedByServiceType = tariffSection.getTariffs().stream()
                .collect(Collectors.groupingBy(TariffDto::getServiceType));

        return tariffSection.getTariffs()
                .stream()
                .filter(t -> filteringByDate(t, groupedByServiceType, date))
                .collect(Collectors.toList());

    }

    private boolean filteringByDate(TariffDto tariff,
                                   Map<MaterialTechnicalResourceNodeDto, List<TariffDto>> groupedByServiceType,
                                   LocalDate date) {
        return groupedByServiceType.get(tariff.getServiceType()).stream()
                .filter(t -> t.getStartDate().isBefore(date) || t.getStartDate().isEqual(date))
                .max(Comparator.comparing(TariffDto::getStartDate))
                .filter(tariffByDate -> tariffByDate.equals(tariff))
                .isPresent();
    }
}
