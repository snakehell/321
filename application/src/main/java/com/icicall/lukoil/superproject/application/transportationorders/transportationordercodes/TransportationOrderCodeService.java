package com.icicall.lukoil.superproject.application.transportationorders.transportationordercodes;

import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrderCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderCodeService {

    TransportationOrderCodes transportationOrderCodes;

    @Transactional
    public TransportationOrderCode save(TransportationOrderCode transportationOrderCode) {
        return transportationOrderCodes.add(transportationOrderCode);
    }
}
