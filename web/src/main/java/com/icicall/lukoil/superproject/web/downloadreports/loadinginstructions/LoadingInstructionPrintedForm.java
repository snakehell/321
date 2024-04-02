package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import lombok.val;

import java.math.BigDecimal;
import java.util.List;

import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;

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
    List<UnloadPointPrintedForm> unloadPoints;
    List<BlToBeMarkedBlockPrintedForm> blToBeMarkedBlocks;
    NotifyParty notifyParty;
    DocumentaryInstructionPrintedForm documentaryInstructions;
    DistributionPrintedForm distribution;
    ExecutivePrintedForm executive;
    List<DetailItemPrintedForm> details;
    boolean hasRouteTelegram;

    @Value
    public static class UnloadPointPrintedForm {

        public UnloadPointPrintedForm(LoadingInstructionUnloadPointDto loadingInstructionUnloadPoint,
                                      boolean needToDisplayBlNumber) {
            destination = loadingInstructionUnloadPoint.getUnloadPoint().getDestination();

            val format = " (B/L %s):";
            val blNumber = loadingInstructionUnloadPoint.getBillOfLadingNumber();

            billOfLadingNumber = needToDisplayBlNumber
                    ? String.format(format, blNumber)
                    : extractField(blNumber, num -> String.format(format, num), ":");
        }

        public UnloadPointPrintedForm() {
            this.destination = null;
            this.billOfLadingNumber = ":";
        }

        String billOfLadingNumber;
        String destination;
    }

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
