package com.icicall.lukoil.superproject.common.web.plannedorders;

import com.icicall.lukoil.superproject.common.DocumentInfo;
import com.icicall.lukoil.superproject.common.DocumentInfoImpl;
import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.plannedorders.PlannedOrderContent;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PlannedOrderDto implements Serializable, Identifiable<UUID>, PlannedOrderContent {
    @EqualsAndHashCode.Include
    UUID id;
    YearMonth period;
    CargoType cargoType;
    String outgoingNumber;
    LocalDate letterDate;
    int changeNumber;
    String header;
    Integer appendixNumber;
    CounterpartyDto consignor;
    PlanningPeriodType type;
    ContractDto transportationContract;
    AuthorityDocumentDto authorityDocument;
    String addressee;
    String changedOutgoingNumber;
    LocalDate changedDate;
    Instant lastChangeTimestamp;
    @Builder.Default
    List<SettingDto> settings = new ArrayList<>();
    @Builder.Default
    List<PlannedOrderItemDto> plannedOrderItems = new ArrayList<>();
    @Builder.Default
    List<ResponsiblePersonDto> executors = new ArrayList<>();
    @Builder.Default
    List<PlannedOrderCommentDto> comments = new ArrayList<>();

    boolean initiated;

    @Override
    public String getPlannedOrderNumber() {
        return outgoingNumber;
    }

    @Override
    public LocalDate getPlannedOrderDate() {
        return letterDate;
    }

    @Override
    public Integer getPlannedOrderChangeNumber() {
        return changeNumber;
    }

    public DocumentInfo getChangedInfo() {
        return new DocumentInfoImpl(changedOutgoingNumber, changedDate);
    }
}
