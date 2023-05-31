package com.icicall.lukoil.superproject.application.transportationorders.paymenttypes;

import com.icicall.lukoil.superproject.domain.main.transportationorders.PaymentType;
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
public class PaymentTypeService {
    PaymentTypes paymentTypes;

    public Optional<PaymentType> findByCode(String code) {
        return paymentTypes.findByCode(code);
    }
}
