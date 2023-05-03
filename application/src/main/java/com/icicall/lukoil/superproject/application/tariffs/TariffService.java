package com.icicall.lukoil.superproject.application.tariffs;

import com.icicall.lukoil.superproject.common.web.tariffs.TariffDto;
import com.icicall.lukoil.superproject.domain.main.tariffs.Tariff;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TariffService {
    Tariffs tariffs;
    TariffMapper mapper;

    public TariffDto get(UUID id) {
        return mapper.mapToDto(tariffs.get(id));
    }

    @Transactional
    public Tariff save(TariffDto dto) {
        Tariff tariff = mapper.mapToEntity(dto);
        return tariffs.add(tariff);
    }
}
