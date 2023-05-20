package com.icicall.lukoil.superproject.application.subsoiltracts;

import com.icicall.lukoil.superproject.domain.main.subsoiltracts.SubsoilTract;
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
public class SubsoilTractService {
    SubsoilTracts subsoilTracts;

    public Optional<SubsoilTract> findByCode(Integer code) {
        return subsoilTracts.findByCode(code);
    }

    @Transactional
    public SubsoilTract save(SubsoilTract subsoilTract) {
        return subsoilTracts.add(subsoilTract);
    }
}
