package com.icicall.lukoil.superproject.application.uoms;

import com.icicall.lukoil.superproject.common.web.uoms.UomDto;
import com.icicall.lukoil.superproject.domain.main.uoms.Uom;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UomService {
    Uoms uoms;
    UomMapper mapper;

    public Optional<Uom> findByCode(String code) {
        return uoms.findByCode(code);
    }

    public UomDto getByCode(String code) {
        return findByCode(code)
                .map(mapper::mapToDto)
                .orElseThrow();
    }
}
