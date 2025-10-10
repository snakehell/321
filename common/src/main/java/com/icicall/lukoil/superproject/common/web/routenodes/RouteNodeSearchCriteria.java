package com.icicall.lukoil.superproject.common.web.routenodes;

import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.enums.RouteNodePointType;
import com.icicall.lukoil.superproject.common.web.enums.TransportationType;
import lombok.Builder;
import lombok.Value;

import java.util.Collection;
import java.util.UUID;

@Value
@Builder
public class RouteNodeSearchCriteria {
    /**
     * Используется для исключения(boolean addable = false) или для выборки(boolean addable = true).
     * Транспортных узлов, связанных с выбранным контрагентом.
     */
    CounterpartyLinkSearchCondition counterpartyLinkSearchCondition;
    String nameOrKnoteTemplate;
    /**
     * Строка поиска по коду КССС (по точному совпадению, регистрозависимый).
     */
    String code;
    /**
     * Строка поиска по коду knote (по точному совпадению, регистронезависимый).
     */
    String knote;
    TransportationType transportationType;
    CargoType cargoType;
    /**
     * Строка поиска по наименованию (по точному совпадению, регистрозависимый).
     */
    String name;
    Boolean onlyActive;

    /**
     *  Используется для применения ограничения пользователя по пунктам отправления/назначения.
     */
    RouteNodePointType pointType;
    String username;
    /**
     * Используется для поиска по id.
     */
    Collection<UUID> ids;
}
