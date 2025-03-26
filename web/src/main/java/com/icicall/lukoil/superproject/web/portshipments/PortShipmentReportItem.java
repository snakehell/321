package com.icicall.lukoil.superproject.web.portshipments;

import com.icicall.lukoil.superproject.common.web.portshipments.PortShipmentGroupItem;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionShipmentStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class PortShipmentReportItem {
    PortShipmentGroupItem port;
    int number;
    String position;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    String notes;
    LocalDate firstShipDate;
    String shipDates;
    String tankerName;
    BigDecimal plannedVolume;
    String factGross;
    String factNet;
    String factBbl;
    BigDecimal summaryFactGross;
    BigDecimal summaryFactNet;
    BigDecimal summaryFactBbl;
    String destination;
    boolean hasLoadingInstructions;
    TankerloadPositionShipmentStatus status;
    String grade;
    String buyer;
    LocalDate firstBlDate;
    String blDates;
    String tankerFlag;
    String contract;
    LocalDate firstCpDate;
    String cpDates;
    String surveyorName;
}
