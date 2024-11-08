package com.icicall.lukoil.superproject.web.downloadreports.loadinginstructions;

import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.LoadingInstructionUnloadPointDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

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
    String surveyorName;
    BigDecimal quantity;
    String quantityDescription;
    String buyer;
    String buyerEmail;
    List<UnloadPointPrintedForm> unloadPoints;
    List<BlToBeMarkedBlockPrintedForm> blToBeMarkedBlocks;
    NotifyParty notifyParty;
    DocumentaryInstructionPrintedForm documentaryInstructions;
    DistributionPrintedForm distribution;
    ResponsiblePersonDto executive;
    List<DetailItemPrintedForm> details;
    List<String> buyerRequirements;
    boolean hasRouteTelegram;

    /**
     * Месяц в поле Position в печатной форме (берется из поля Партия по).
     * Поле используется для генерации названия файла в печатной форме.
     */
    String monthNumber;
    /**
     * Дата погрузки с - Дата погрузки по, если оба поля заполнены.
     * Иначе Партия с - Партия по.
     * Поле используется для генерации названия файла в печатной форме.
     */
    String tankerloadDatesPeriod;

    @Value
    public static class UnloadPointPrintedForm {
        String billOfLadingNumber;
        String destination;

        public UnloadPointPrintedForm(LoadingInstructionUnloadPointDto loadingInstructionUnloadPoint) {
            destination = loadingInstructionUnloadPoint.getUnloadPoint().getDestination();
            billOfLadingNumber = extractField(loadingInstructionUnloadPoint.getBillOfLadingNumber(),
                    num -> String.format(" (B/L %s)", num));
        }

        public UnloadPointPrintedForm() {
            this.destination = null;
            this.billOfLadingNumber = null;
        }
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
        List<DocumentaryInstructionItemPrintedForm> billsOfLading;
        List<DocumentaryInstructionItemPrintedForm> certificates;
        List<DocumentaryInstructionItemPrintedForm> cargoManifests;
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
