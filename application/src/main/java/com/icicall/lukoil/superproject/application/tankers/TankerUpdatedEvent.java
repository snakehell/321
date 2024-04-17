package com.icicall.lukoil.superproject.application.tankers;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TankerUpdatedEvent {
    String notifyType;
    String updateDateTime;
    String userFullName;
    String tankerName;
    String tankerId;
    String imo;
    String mmsi;
}
