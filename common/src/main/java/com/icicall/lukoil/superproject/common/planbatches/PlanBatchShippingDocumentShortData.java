package com.icicall.lukoil.superproject.common.planbatches;

import lombok.Value;

import java.io.Serializable;
import java.util.UUID;

@Value
public class PlanBatchShippingDocumentShortData implements Serializable {
    Integer planBatchId;
    UUID shippingDocumentId;
}
