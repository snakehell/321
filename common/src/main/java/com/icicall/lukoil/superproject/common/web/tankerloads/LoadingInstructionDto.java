package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.cargoacceptance.CargoAcceptanceTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.LoadType;
import com.icicall.lukoil.superproject.common.web.freightconditions.FreightConditionDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.signingconditions.SigningConditionDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoadingInstructionDto implements Serializable, Identifiable<UUID> {
    @Builder.Default
    @EqualsAndHashCode.Include
    UUID id = UUID.randomUUID();
    String number;
    LocalDate creationDate;
    LocalDate charterPartyDate;
    OilTypeDto oilType;
    TankerloadDto tankerload;
    CounterpartyDto customer;
    ResponsiblePersonDto addressee;
    LoadType loadType;
    ResponsiblePersonDto executive;
    FreightConditionDto freightCondition;
    CargoAcceptanceTypeDto cargoAcceptanceType;
    String consignee;
    NotifyPartyDto notifyParty;
    SigningConditionDto signingCondition;
    @Builder.Default
    List<LoadingInstructionDocumentDto> documents = new ArrayList<>();
    @Builder.Default
    List<LoadingInstructionUnloadPointDto> unloadPoints = new ArrayList<>();
    @Builder.Default
    List<LoadingInstructionBuyerRequirementDto> buyerRequirements = new ArrayList<>();

    public void sortUnloadPoints() {
        unloadPoints.sort(Comparator.comparing(LoadingInstructionUnloadPointDto::getBillOfLadingNumber,
                Comparator.nullsLast(Comparator.naturalOrder())));
    }
}
