package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActDto;
import lombok.Value;

@Value
public class RelatedShipmentDto {
    TankerloadPositionDto tankerloadPosition;
    TransshipmentActDto transshipmentAct;
    boolean onlyOneOutsideAct;
}
