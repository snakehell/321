package com.icicall.lukoil.superproject.application.customcargodeclarations;

import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.customcargodeclarations.CustomCargoDeclaration;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomCargoDeclarationService {
    CustomCargoDeclarations customCargoDeclarations;
    CustomCargoDeclarationMapper mapper;

    public Optional<CustomCargoDeclaration> findByNumber(@NonNull String number) {
        return customCargoDeclarations.findByNumber(number);
    }

    @Transactional
    public CustomCargoDeclaration save(CustomCargoDeclaration ccd) {
        return customCargoDeclarations.add(ccd);
    }

    public CustomCargoDeclarationDto get(UUID id) {
        return mapper.mapToDto(customCargoDeclarations.get(id));

    }

    public Collection<CustomCargoDeclarationDto> getAll(@NonNull CustomCargoDeclarationSearchCriteria searchCriteria) {
        return customCargoDeclarations.getAll(searchCriteria).stream()
                .map(mapper::mapToDto)
                .collect(Collectors.toList());
    }
}
