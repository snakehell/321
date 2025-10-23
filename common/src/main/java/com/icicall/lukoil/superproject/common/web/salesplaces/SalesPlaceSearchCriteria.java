package com.icicall.lukoil.superproject.common.web.salesplaces;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.countries.CountryDto;
import com.icicall.lukoil.superproject.common.web.enums.Market;
import lombok.Builder;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class SalesPlaceSearchCriteria {
    String nameTemplate;
    String code;
    CountryDto country;
    String countryNameTemplate;
    Boolean active;
    Market market;
    CounterpartyDto producer;
    CargoType cargoType;
    UUID supplyDirectionId;
    UUID businessOperationId;
    String username;
    boolean restricted;
    /**
    * Флаг для поиска районов сбыта, которые присутствуют в справочнике "Грузопотоки".
    */
    boolean onlyActive;
    Collection<UUID> ids;
}
