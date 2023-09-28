package com.icicall.lukoil.superproject.application.subsoiltracts;

import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractDto;
import com.icicall.lukoil.superproject.common.subsoiltracts.SubsoilTractSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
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
public class SubsoilTractService {
    SubsoilTracts subsoilTracts;
    SubsoilTractMapper mapper;

    public Optional<SubsoilTract> findByCode(Integer code) {
        return subsoilTracts.findByCode(code);
    }

    @Transactional
    public SubsoilTract save(SubsoilTract subsoilTract) {
        return subsoilTracts.add(subsoilTract);
    }

    public List<SubsoilTractDto> getAll(@NonNull SubsoilTractSearchCriteria searchCriteria) {
        return subsoilTracts.getAll(searchCriteria)
                .stream()
                .map(mapper::mapToDto)
                .collect(toList());
    }

    public SubsoilTractDto get(UUID id) {
        return mapper.mapToDto(subsoilTracts.get(id));
    }
}
