package com.icicall.lukoil.superproject.application.tariffsections;

import com.icicall.lukoil.superproject.application.tariffs.TariffMapper;
import com.icicall.lukoil.superproject.application.tariffs.Tariffs;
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
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffSectionService {

    TariffsReportQuery tariffsReportQuery;
    TariffSections tariffSections;
    Tariffs tariffs;
    TariffSectionMapper mapper;
    TariffSectionForChooserMapper forChooserMapper;
    TariffMapper tariffMapper;

    public List<TariffSectionDto> getForChooser(@NonNull TariffSectionSearchCriteria searchCriteria) {
        List<TariffSectionDto> found = tariffSections.getForChooser(searchCriteria)
                .stream()
                .map(forChooserMapper::mapToDto)
                .collect(toList());

        if (!CollectionUtils.isEmpty(found) && searchCriteria.getTariffsFilterDate() != null) {
            Map<UUID, TariffSectionDto> tariffSectionsMap = found.stream()
                    .collect(Collectors.toMap(TariffSectionDto::getId, Function.identity()));

            tariffs.findTariffsOnDate(tariffSectionsMap.keySet(), searchCriteria.getTariffsFilterDate())
                    .forEach(t -> {
                        TariffSectionDto tariffSection = tariffSectionsMap.get(t.getTariffSection().getId());
                        if (tariffSection != null) {
                            tariffSection.getTariffs()
                                    .add(tariffMapper.mapToDto(t));
                        }
                    });
        }

        return found;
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
