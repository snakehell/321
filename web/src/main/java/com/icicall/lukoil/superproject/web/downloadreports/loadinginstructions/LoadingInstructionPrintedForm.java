package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
public class LoadingInstructionPrintedForm {
    String instr;
    String vesselRu;
    String to;
    String attn;
    String date;
    String ourRef;
    String vesselEn;
    String product;
    String position;
    BigDecimal quantity;
    String quantityDescription;
    String buyer;
    String buyerEmail;
    String destination;
    List<BlToBeMarkedBlockPrintedForm> blToBeMarkedBlocks;
    NotifyParty notifyParty;
    DocumentaryInstructionPrintedForm documentaryInstructions;
    DistributionPrintedForm distribution;
    ExecutivePrintedForm executive;
    List<DetailItemPrintedForm> details;
    boolean hasRouteTelegram;

    @Value
    public static class BlToBeMarkedBlockPrintedForm {
        String title = "B/L TO BE MARKED:";
        String blMark;
    }

    @Value
    @AllArgsConstructor
    public static class NotifyParty {
        String title = "SHOWING NOTIFY PARTY:";
        String notifyParty;
    }

    //Documents divided to keep documents in order
    @Value
    @Builder
    public static class DocumentaryInstructionPrintedForm {
        DocumentaryInstructionItemPrintedForm billsOfLading;
        List<DocumentaryInstructionItemPrintedForm> certificates;
        DocumentaryInstructionItemPrintedForm cargoManifest;
        List<DocumentaryInstructionItemPrintedForm> others;
        boolean isPresentAnyCountersign;
    }

    @Value
    @Builder
    public static class DocumentaryInstructionItemPrintedForm {
        String documentName;
        String originalsNumber;
        String copiesNumber;
        Boolean independentInspectorsCountersign;
    }

    @Value
    @Builder
    public static class DistributionPrintedForm {
        String originalDocsInfo;
        String copyDocsInfo;
    }

    @Value
    @Builder
    public static class ExecutivePrintedForm {
        String name;
        String lastName;
        String company;
        String phoneNumber;
        String email;
        String additionalInfo;
    }

    @Value
    @Builder
    public static class DetailItemPrintedForm {
        Integer billOfLadingPlanNumber;
        String resources;
        BigDecimal quantity;
        String salesContract;
        String purchaseContract;
        String telegram;
        String deliveryAcceptancePoint;
    }

    @Value
    public static class DetailsGroupBy {
        Integer billOfLadingPlanNumber;
        String producer;
        String salesContract;
        String purchaseContract;
    }
}
