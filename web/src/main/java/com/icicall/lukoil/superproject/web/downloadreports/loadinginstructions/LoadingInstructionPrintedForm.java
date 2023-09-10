package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_BIG_DECIMAL;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_DETAILS;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_DISTRIBUTION;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_DOCUMENTARY_INSTRUCTION;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_DOCUMENTARY_INSTRUCTION_ITEM;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_DOC_INSTRUCTION_ITEM;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_EXECUTIVE;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_STRING_LIST;
import static com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions.LoadingInstructionPrintedForm.DefaultValues.DEFAULT_VALUE;

@Value
@Builder
public class LoadingInstructionPrintedForm {
    @Builder.Default
    String instr = DEFAULT_VALUE;
    @Builder.Default
    String vesselRu = DEFAULT_VALUE;
    @Builder.Default
    String to = DEFAULT_VALUE;
    @Builder.Default
    String attn = DEFAULT_VALUE;
    @Builder.Default
    String date = DEFAULT_VALUE;
    @Builder.Default
    String ourRef = DEFAULT_VALUE;
    @Builder.Default
    String vesselEn = DEFAULT_VALUE;
    @Builder.Default
    String product = DEFAULT_VALUE;
    @Builder.Default
    String position = DEFAULT_VALUE;
    @Builder.Default
    String quantity = DEFAULT_VALUE;
    @Builder.Default
    String buyer = DEFAULT_VALUE;
    @Builder.Default
    String buyerEmail = DEFAULT_VALUE;
    @Builder.Default
    List<String> blToBeMarkedBlocks = DEFAULT_STRING_LIST;
    @Builder.Default
    DocumentaryInstructionPrintedForm documentaryInstructions = DEFAULT_DOCUMENTARY_INSTRUCTION;
    @Builder.Default
    DistributionPrintedForm distribution = DEFAULT_DISTRIBUTION;
    @Builder.Default
    ExecutivePrintedForm executive = DEFAULT_EXECUTIVE;
    @Builder.Default
    List<DetailItemPrintedForm> details = DEFAULT_DETAILS;

    @Value
    @Builder
    public static class BlToBeMarkedBlockPrintedForm {
        @Builder.Default
        String freightConditions = DEFAULT_VALUE;
        @Builder.Default
        String cargoAcceptance = DEFAULT_VALUE;
        @Builder.Default
        String consignee = DEFAULT_VALUE;
        @Builder.Default
        String notifyParty = DEFAULT_VALUE;
        @Builder.Default
        String signingConditions = DEFAULT_VALUE;
    }

    //Documents divided to keep documents in order
    @Value
    @Builder
    public static class DocumentaryInstructionPrintedForm {
        @Builder.Default
        DocumentaryInstructionItemPrintedForm billsOfLading = DEFAULT_DOC_INSTRUCTION_ITEM;
        @Builder.Default
        List<DocumentaryInstructionItemPrintedForm> certificates =
                DEFAULT_DOCUMENTARY_INSTRUCTION_ITEM;
        @Builder.Default
        List<DocumentaryInstructionItemPrintedForm> others =
                DEFAULT_DOCUMENTARY_INSTRUCTION_ITEM;
    }

    @Value
    @Builder
    public static class DocumentaryInstructionItemPrintedForm {
        @Builder.Default
        String documentName = DEFAULT_VALUE;
        @Builder.Default
        String originalsNumber = DEFAULT_VALUE;
        @Builder.Default
        String copiesNumber = DEFAULT_VALUE;
        @Builder.Default
        Boolean independentInspectorsCountersign = null;
    }

    @Value
    @Builder
    public static class DistributionPrintedForm {
        @Builder.Default
        String originalDocsInfo = DEFAULT_VALUE;
        @Builder.Default
        String copyDocsInfo = DEFAULT_VALUE;
    }

    @Value
    @Builder
    public static class ExecutivePrintedForm {
        @Builder.Default
        String name = DEFAULT_VALUE;
        @Builder.Default
        String lastName = DEFAULT_VALUE;
        @Builder.Default
        String company = DEFAULT_VALUE;
        @Builder.Default
        String phoneNumber = DEFAULT_VALUE;
        @Builder.Default
        String email = DEFAULT_VALUE;
        @Builder.Default
        String additionalInfo = DEFAULT_VALUE;
    }

    @Value
    @Builder
    public static class DetailItemPrintedForm {
        @Builder.Default
        String resources = DEFAULT_VALUE;
        @Builder.Default
        BigDecimal quantity = DEFAULT_BIG_DECIMAL;
        @Builder.Default
        String salesContract = DEFAULT_VALUE;
        @Builder.Default
        String purchaseContract = DEFAULT_VALUE;
        @Builder.Default
        String telegram = DEFAULT_VALUE;
        @Builder.Default
        String deliveryAcceptancePoint = DEFAULT_VALUE;
    }

    @Value
    public static class DetailsGroupBy {
        String producer;
        String salesContract;
        String purchaseContract;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class DefaultValues {
        static final String DEFAULT_VALUE = "";
        static final BigDecimal DEFAULT_BIG_DECIMAL = BigDecimal.ZERO;
        static final List<String> DEFAULT_STRING_LIST = new ArrayList<>();
        static final DocumentaryInstructionPrintedForm DEFAULT_DOCUMENTARY_INSTRUCTION =
                DocumentaryInstructionPrintedForm.builder().build();
        static final DocumentaryInstructionItemPrintedForm DEFAULT_DOC_INSTRUCTION_ITEM =
                DocumentaryInstructionItemPrintedForm.builder().build();
        static final List<DocumentaryInstructionItemPrintedForm> DEFAULT_DOCUMENTARY_INSTRUCTION_ITEM =
                new ArrayList<>();
        static final DistributionPrintedForm DEFAULT_DISTRIBUTION = DistributionPrintedForm.builder().build();
        static final ExecutivePrintedForm DEFAULT_EXECUTIVE = ExecutivePrintedForm.builder().build();
        static final List<DetailItemPrintedForm> DEFAULT_DETAILS = new ArrayList<>();
    }
}
