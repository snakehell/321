package com.icicall.lukoil.superproject.application.subsoillicences;

import com.icicall.lukoil.superproject.domain.main.subsoillicences.SubsoilLicence;

import java.util.Optional;

public interface SubsoilLicences {
    Optional<SubsoilLicence> findByCode(Integer code);

    SubsoilLicence add(SubsoilLicence subsoilLicence);
}
