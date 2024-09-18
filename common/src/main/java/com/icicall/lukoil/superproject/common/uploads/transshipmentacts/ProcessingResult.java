package com.icicall.lukoil.superproject.common.uploads.transshipmentacts;

import lombok.Value;

import java.util.List;

@Value(staticConstructor = "of")
public class ProcessingResult {
    List<ProcessedActPosition> receipts;
    List<ProcessedActPosition> dispatches;
}
