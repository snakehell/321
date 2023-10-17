package com.icicall.lukoil.superproject.common.web.tankerloads;

import com.icicall.lukoil.superproject.common.Identifiable;
import com.icicall.lukoil.superproject.common.oiltypes.OilTypeDto;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.LoadType;
import com.icicall.lukoil.superproject.common.web.unloadpoints.UnloadPointDto;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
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
    OilTypeDto oilType;
    TankerloadDto tankerload;
    CounterpartyDto customer;
    CounterpartyDto counterparty;
    String addressee;
    LoadType loadType;
    String executor;
    String freightConditions;
    CargoAcceptanceTypeDto cargoAcceptanceType;
    String consignee;
    NotifyPartyDto notifyParty;
    String signingConditions;
    UnloadPointDto unloadPoint;
    @Builder.Default
    List<LoadingInstructionDocumentDto> documents = new ArrayList<>();
}
