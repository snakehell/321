package com.icicall.lukoil.superproject.application.tankerloads;

import com.icicall.lukoil.superproject.common.web.tankerloads.SearchCriteria;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadActualLoadingDataDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadReportDto;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TankerloadService {
    TankerloadsReportQuery reportQuery;
    TankerloadActualLoadingDataQuery actualLoadingDataQuery;
    Tankerloads tankerloads;
    TankerloadMapper mapper;

    public List<TankerloadReportDto> getReport(@NonNull SearchCriteria searchCriteria) {
        return reportQuery.perform(searchCriteria);
    }

    public TankerloadDto get(@NonNull UUID id) {
        return mapper.mapToDto(tankerloads.get(id));
    }

    public Optional<TankerloadActualLoadingDataDto> getActualLoadingData(@NonNull UUID id) {
        return actualLoadingDataQuery.getActualLoadingData(id);
    }

    @Transactional
    public void save(TankerloadDto tankerload) {
        tankerloads.add(mapper.mapToEntity(tankerload));
    }
}
