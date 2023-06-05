package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.common.tankers.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionChooserSearchCriteria;
import com.icicall.lukoil.superproject.common.web.tariffsections.TariffSectionDto;
import com.icicall.lukoil.superproject.domain.main.tariffsections.TariffSection;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionService {

    TariffSections tariffSections;
    TariffSectionMapper mapper;

    public List<TariffSectionDto> getAll(@NonNull SearchCriteria searchCriteria) {
        return tariffSections.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public List<TariffSectionDto> getForChooser(@NonNull TariffSectionChooserSearchCriteria searchCriteria) {
        return tariffSections.getForChooser(searchCriteria).stream()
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
}
