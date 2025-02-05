package com.icicall.lukoil.superproject.application.subsoillicences;

import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;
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
public class SubsoilLicenceService {
    SubsoilLicences subsoilLicences;

    public Optional<SubsoilLicence> findByCode(Integer code) {
        return subsoilLicences.findByCode(code);
    }

    @Transactional
    public SubsoilLicence save(SubsoilLicence subsoilLicence) {
        return subsoilLicences.add(subsoilLicence);
    }
}
