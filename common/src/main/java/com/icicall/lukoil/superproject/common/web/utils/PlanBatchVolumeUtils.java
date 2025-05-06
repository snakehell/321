package com.icicall.lukoil.superproject.common.web.utils;

import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.shippingdocuments.ShippingDocumentDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.math.BigDecimal;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PlanBatchVolumeUtils {

    public static BigDecimal buildGostLeftVolume(@NonNull PlanBatchDto planBatch) {
        return buildGostLeftVolume(planBatch.getAmount().getValue(),
                extractField(planBatch.getShippingDocument(), ShippingDocumentDto::getQuantityOut),
                planBatch.getShippedGostVolume(),
                planBatch.getBusinessOperation().isTransportable());
    }

    public static BigDecimal buildGostLeftVolume(BigDecimal planBatchVolume,
                                                 BigDecimal quantityOut,
                                                 BigDecimal gostVolume,
                                                 boolean transportable) {

        if (gostVolume == null) {
            return transportable && quantityOut != null ? quantityOut : planBatchVolume;
        }

        return transportable && quantityOut != null
                ? quantityOut.subtract(gostVolume).max(BigDecimal.ZERO)
                : planBatchVolume.subtract(gostVolume).max(BigDecimal.ZERO);
    }
}
