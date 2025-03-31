package com.icicall.lukoil.superproject.common;

import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.ShipmentContent;
import com.icicall.lukoil.superproject.common.web.cargomovement.transshipmentacts.TransshipmentActContent;
import lombok.Value;

import java.time.LocalDate;
import java.util.UUID;

@Value
public class DocumentInfo implements TransshipmentActContent, ShipmentContent {
    UUID id;
    String number;
    LocalDate date;
}
