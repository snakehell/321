package com.icicall.lukoil.superproject.common.web.transportationorders;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.plannedorders.PlannedOrderContent;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.CompoundType;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.salesplaces.SalesPlaceDto;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransportationOrderDto implements Serializable, Identifiable<UUID> {
    @EqualsAndHashCode.Include
    UUID id;
    @ToString.Exclude
    PlanBatchDto planBatch;
    LocalDate creationDate;
    ContractDto transportationContract;
    String number;
    int serialNumber;
    int changeNumber;
    Integer confirmationChangeNumber;
    Integer outgoingNumber;
    LocalDate outgoingNumberDate;
    Market market;
    YearMonth shippingPeriod;
    MaterialTechnicalResourceNodeDto material;
    BigDecimal quantity;
    boolean headLossCalculated;
    RouteNodeDto departurePoint;
    RouteNodeDto destinationPoint;
    SalesPlaceDto salesPlace;
    CountryDto destinationCountry;
    CounterpartyDto producer;
    String producerName;
    CounterpartyDto consignor;
    String consignorName;
    CounterpartyDto consignee;
    String consigneeName;
    CounterpartyDto subConsignee;
    String subConsigneeName;
    CounterpartyDto tariffPayer;
    String tariffPayerName;
    CounterpartyDto exporter;
    String exporterName;
    CounterpartyDto scheduleOwner;
    String scheduleOwnerName;
    String ccd;
    String ccdRecipient;
    String conditions;
    String notes;
    String executive;
    String executivePhoneNumber;
    UUID uploadDocumentHeaderId;
    String portPositionNumber;
    LocalDate shippingDateSince;
    LocalDate shippingDateTill;
    TransportationOrderType transportationOrderType;
    CompoundType compoundType;
    TransportationOrderDto previousTransportationOrder;
    String transportationOrderSignatoryName;
    String transportationOrderSignatoryMiddleName;
    String transportationOrderSignatoryLastName;
    String transportationOrderAuthorityDocumentNumber;
    LocalDate transportationOrderAuthorityDocumentDate;
    String refineryConfirmationSignatoryName;
    String refineryConfirmationSignatoryMiddleName;
    String refineryConfirmationSignatoryLastName;
    String refineryConfirmationAuthorityDocumentNumber;
    LocalDate refineryConfirmationAuthorityDocumentDate;
    LocalDate exportScheduleChangeDate;
    String exportScheduleChangeNumber;
    LocalDate plannedOrderDate;
    String plannedOrderNumber;
    Integer plannedOrderChangeNumber;

    public String getOrderSignatoryFormattedName() {
        return FullNameFormatUtils.formatEndingWithInitials(
                transportationOrderSignatoryName,
                transportationOrderSignatoryMiddleName,
                transportationOrderSignatoryLastName);
    }

    public String getConfirmationSignatoryFormattedName() {
        return FullNameFormatUtils.formatEndingWithInitials(
                refineryConfirmationSignatoryName,
                refineryConfirmationSignatoryMiddleName,
                refineryConfirmationSignatoryLastName);
    }

    public String getExecutiveNameWithInitials() {
        return FullNameFormatUtils.formatEndingWithInitials(executive);
    }

    public PlannedOrderContent getPlannedOrderContent() {
        return new PlannedOrderContent() {
            @Override
            public String getPlannedOrderNumber() {
                return plannedOrderNumber;
            }

            @Override
            public LocalDate getPlannedOrderDate() {
                return plannedOrderDate;
            }

            @Override
            public Integer getPlannedOrderChangeNumber() {
                return plannedOrderChangeNumber;
            }
        };
    }
}
