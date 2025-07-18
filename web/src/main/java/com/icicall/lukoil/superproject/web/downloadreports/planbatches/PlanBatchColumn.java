package com.icicall.lukoil.superproject.web.downloadreports.planbatches;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum PlanBatchColumn {
    PLAN_BATCH_NUMBER(0, "planBatchNumber"),
    PLAN_BATCH_DATE(1, "planBatchDate"),
    PLAN_BATCH_TRANSFER_STATUS(2, "planBatchTransferStatusShort"),
    ORDER_NUMBER(3, "orderNumber"),
    ORDER_CREATE_DATE(4, "orderCreateDate"),
    PLAN_BATCH_STATUS(5, "planBatchStatus"),
    SHIPPING_MONTH(6, "shippingMonth"),
    PLAN_BATCH_TYPE(7, "planBatchType"),
    BUSINESS_OPERATION_NUMBER(8, "businessOperationNumber"),
    MARKET(9, "market"),
    SHIPMENT_CONDITION(10, "shipmentCondition"),
    PRODUCT(11, "product"),
    OIL_TYPE(12, "oilType"),
    PRODUCER(13, "producer"),
    DEPARTURE_POINT(14, "departurePoint"),
    SALES_PLACE(15, "salesPlace"),
    ENLARGED_DIRECTION_FULL(16, "enlargedDirectionFull"),
    MASS_NET_IN_TONS(17, "massNetInTons"),
    HEAD_MASS_NET_IN_TONS(18, "headMassNetInTons"),
    TAIL_MASS_NET_IN_TONS(19, "tailMassNetInTons"),
    PAYMENT_ASSIGNMENT_NUMBER(20, "paymentAssignmentNumber"),
    PAYMENT_ASSIGNMENT_DATE(21, "paymentAssignmentDate"),
    PAYMENT_ASSIGNMENT_TRANSFER_STATUS_SHORT(22, "paymentAssignmentTransferStatusShort"),
    PAYMENT_ASSIGNMENT_STATUS(23, "paymentAssignmentStatus"),
    ROUTE_TELEGRAM_NUMBER(24, "routeTelegramNumber"),
    ROUTE_TELEGRAM_DATE(25, "routeTelegramDate"),
    ROUTE_TELEGRAM_TRANSFER_STATUS_SHORT(26, "routeTelegramTransferStatusShort"),
    RECONCILIATION_ROUTE_TELEGRAM_STATUS(27, "reconciliationRouteTelegramStatus"),
    RECONCILIATION_ACTUAL_MASS_STATUS(28, "reconciliationActualMassStatus"),
    RECONCILIATION_ROUTE_TELEGRAM_MASS(29, "reconciliationRouteTelegramMass"),
    RECONCILIATION_ACTUAL_MASS(30, "reconciliationActualMass"),
    TRANSPORTATION_CONTRACT(31, "transportationContract"),
    PURCHASE_CONTRACT(32, "purchaseContract"),
    SALES_AGENCY_CONTRACT(33, "salesAgencyContract"),
    NOMINATION_POSITION(34, "nominationPosition"),
    TEMPORARY_CUSTOM_CARGO_DECLARATION_NUMBER(35, "temporaryCustomCargoDeclarationNumber"),
    TEMPORARY_CUSTOM_CARGO_DECLARATION_DATE(36, "temporaryCustomCargoDeclarationDate"),
    FULL_CUSTOM_CARGO_DECLARATION_NUMBER(37, "fullCustomCargoDeclarationNumber"),
    FULL_CUSTOM_CARGO_DECLARATION_DATE(38, "fullCustomCargoDeclarationDate"),
    CONSIGNEE(39, "consignee"),
    NUMBER_OF_ACCEPTANCE_TO_COMMISSION_ACTS(40, "numberOfAcceptanceToCommissionActs"),
    LICENSE_AREAS(41, "licenseAreas"),
    LOSS_COEFFICIENT_CALC_SHORT(42, "lossCoefficientCalcShort"),
    ACCEPTED_NET_IN_TONS(43, "acceptedNetInTons"),
    ACCEPTED_GOST_IN_TONS(44, "acceptedGostInTons"),
    ACCEPTED_NET_LEFT_IN_TONS(45, "acceptedNetLeftInTons"),
    ACCEPTED_GROSS_IN_TONS(46, "acceptedGrossInTons"),
    ACCEPTED_BARREL(47, "acceptedBarrel"),
    SHIPPED_NET_IN_TONS(48, "shippedNetInTons"),
    SHIPPED_GOST_IN_TONS(49, "shippedGostInTons"),
    SHIPPED_NET_LEFT_IN_TONS(50, "shippedNetLeftInTons"),
    SHIPPED_GOST_LEFT_IN_TONS(51, "shippedGostLeftInTons"),
    SHIPPED_GROSS_IN_TONS(52, "shippedGrossInTons"),
    SHIPPED_BARRELS(53, "shippedBarrels"),
    RESOURCE_OWNER(54, "resourceOwner"),
    EXECUTOR(55, "executor"),
    FREIGHT_COSTS_TRANSFER_STATUS(56, "freightCostsTransferStatus");

    @Getter
    int columnIndex;

    @Getter
    String columnName;
}
