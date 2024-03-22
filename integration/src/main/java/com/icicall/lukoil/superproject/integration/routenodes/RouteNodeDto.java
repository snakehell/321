package com.icicall.lukoil.superproject.integration.routenodes;

import lombok.Value;

import javax.validation.constraints.NotBlank;

/**
 * Справочник КССС "Транспортные узлы".
 */
@Value
public class RouteNodeDto {

    /**
     * Код КССС.
     */
    @NotBlank(message = "Код КССС транспортного узла не указан")
    String code;

    /**
     * Наименование.
     */
    @NotBlank(message = "Наименование транспортного узла не указано")
    String name;

    /**
     * Наименование (англ).
     */
    String englishName;

    /**
     * Поле KNOTE в таблице LTRANS.EL_K_ROUTE_NODE.
     */
    String knote;

    /**
     * Поле STREKL в таблице LTRANS.EL_K_ROUTE_NODE.
     */
    String railwayName;

    /**
     * Признак активности.
     */
    Boolean active;
}
