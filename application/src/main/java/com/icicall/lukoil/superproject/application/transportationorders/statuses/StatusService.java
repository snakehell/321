package com.icicall.lukoil.superproject.application.transportationorders.statuses;

import com.icicall.lukoil.superproject.domain.main.transportationorders.Status;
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
public class StatusService {
    Statuses statuses;

    public Optional<Status> findByCode(String code) {
        return statuses.findByCode(code);
    }
}
