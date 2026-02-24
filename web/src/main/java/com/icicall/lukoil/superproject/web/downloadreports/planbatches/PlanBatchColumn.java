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
    BUYER(14, "buyer"),
    DEPARTURE_POINT(15, "departurePoint"),
    SALES_PLACE(16, "salesPlace"),
    ENLARGED_DIRECTION_FULL(17, "enlargedDirectionFull"),
    MASS_NET_IN_TONS(18, "massNetInTons"),
    HEAD_MASS_NET_IN_TONS(19, "headMassNetInTons"),
    TAIL_MASS_NET_IN_TONS(20, "tailMassNetInTons"),
    PAYMENT_ASSIGNMENT_NUMBER(21, "paymentAssignmentNumber"),
    PAYMENT_ASSIGNMENT_DATE(22, "paymentAssignmentDate"),
    PAYMENT_ASSIGNMENT_TRANSFER_STATUS_SHORT(23, "paymentAssignmentTransferStatusShort"),
    PAYMENT_ASSIGNMENT_STATUS(24, "paymentAssignmentStatus"),
    ROUTE_TELEGRAM_NUMBER(25, "routeTelegramNumber"),
    ROUTE_TELEGRAM_DATE(26, "routeTelegramDate"),
    ROUTE_TELEGRAM_TRANSFER_STATUS_SHORT(27, "routeTelegramTransferStatusShort"),
    RECONCILIATION_ROUTE_TELEGRAM_STATUS(28, "reconciliationRouteTelegramStatus"),
    RECONCILIATION_ACTUAL_MASS_STATUS(29, "reconciliationActualMassStatus"),
    RECONCILIATION_ROUTE_TELEGRAM_MASS(30, "reconciliationRouteTelegramMass"),
    RECONCILIATION_ACTUAL_MASS(31, "reconciliationActualMass"),
    TRANSPORTATION_CONTRACT(32, "transportationContract"),
    PURCHASE_CONTRACT(33, "purchaseContract"),
    SALES_AGENCY_CONTRACT(34, "salesAgencyContract"),
    NOMINATION_POSITION(35, "nominationPosition"),
    TEMPORARY_CUSTOM_CARGO_DECLARATION_NUMBER(36, "temporaryCustomCargoDeclarationNumber"),
    TEMPORARY_CUSTOM_CARGO_DECLARATION_DATE(37, "temporaryCustomCargoDeclarationDate"),
    FULL_CUSTOM_CARGO_DECLARATION_NUMBER(38, "fullCustomCargoDeclarationNumber"),
    FULL_CUSTOM_CARGO_DECLARATION_DATE(39, "fullCustomCargoDeclarationDate"),
    CONSIGNEE(40, "consignee"),
    NUMBER_OF_ACCEPTANCE_TO_COMMISSION_ACTS(41, "numberOfAcceptanceToCommissionActs"),
    LICENSE_AREAS(42, "licenseAreas"),
    LOSS_COEFFICIENT_CALC_SHORT(43, "lossCoefficientCalcShort"),
    ACCEPTED_NET_IN_TONS(44, "acceptedNetInTons"),
    ACCEPTED_GOST_IN_TONS(45, "acceptedGostInTons"),
    ACCEPTED_NET_LEFT_IN_TONS(46, "acceptedNetLeftInTons"),
    ACCEPTED_GROSS_IN_TONS(47, "acceptedGrossInTons"),
    ACCEPTED_BARREL(48, "acceptedBarrel"),
    SHIPPED_NET_IN_TONS(49, "shippedNetInTons"),
    SHIPPED_GOST_IN_TONS(50, "shippedGostInTons"),
    SHIPPED_NET_LEFT_IN_TONS(51, "shippedNetLeftInTons"),
    SHIPPED_GOST_LEFT_IN_TONS(52, "shippedGostLeftInTons"),
    SHIPPED_GROSS_IN_TONS(53, "shippedGrossInTons"),
    SHIPPED_BARRELS(54, "shippedBarrels"),
    RESOURCE_OWNER(55, "resourceOwner"),
    EXECUTOR(56, "executor"),
    FREIGHT_COSTS_TRANSFER_STATUS(57, "freightCostsTransferStatus");

    @Getter
    int columnIndex;

    @Getter
    String columnName;
}
