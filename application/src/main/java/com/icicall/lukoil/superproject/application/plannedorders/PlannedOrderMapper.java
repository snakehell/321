package com.icicall.lukoil.superproject.application.plannedorders;

import com.icicall.lukoil.superproject.application.AbstractEntityMapper;
import com.icicall.lukoil.superproject.application.DtoMapper;
import com.icicall.lukoil.superproject.application.FullMapping;
import com.icicall.lukoil.superproject.application.contracts.ContractMapper;
import com.icicall.lukoil.superproject.application.counterparties.CounterpartyMapper;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersonsMapper;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocumentFullMapper;
import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.domain.main.enums.CargoType;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrder;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderComment;
import com.icicall.lukoil.superproject.domain.main.plannedorders.PlannedOrderItem;
import com.icicall.lukoil.superproject.domain.main.plannedorders.Setting;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Mapper(uses = {
        PlannedOrderItemMapper.class,
        SettingMapper.class,
        ContractMapper.class,
        CounterpartyMapper.class,
        AuthorityDocumentFullMapper.class,
        ResponsiblePersonsMapper.class,
        PlannedOrderCommentMapper.class
})
public abstract class PlannedOrderMapper extends AbstractEntityMapper<PlannedOrder, PlannedOrderDto, UUID>
        implements DtoMapper<PlannedOrder, PlannedOrderDto> {
    @Override
    @FullMapping
    @Mapping(target = "settings", qualifiedBy = FullMapping.class)
    @Mapping(target = "plannedOrderItems", qualifiedBy = FullMapping.class)
    @Mapping(target = "comments", qualifiedBy = FullMapping.class)
    public abstract PlannedOrder mapToEntity(PlannedOrderDto dto);

    @Override
    public PlannedOrderDto mapToDto(PlannedOrder entity) {
        return mapToDto(entity, entity.getPlannedOrderItems(), entity.getSettings());
    }

    @Mapping(target = "plannedOrderItems", source = "availableItems")
    @Mapping(target = "settings", source = "availableSettings")
    public abstract PlannedOrderDto mapToDto(PlannedOrder entity,
                                             Collection<PlannedOrderItem> availableItems,
                                             Collection<Setting> availableSettings);

    @AfterMapping
    protected PlannedOrder resolveComments(@MappingTarget PlannedOrder plannedOrder) {
        if (plannedOrder.getCargoType() == CargoType.OIL_PRODUCT) {
            plannedOrder.getSettings()
                    .stream()
                    .flatMap(setting -> setting.getGroupedSalesPlaces().stream())
                    .forEach(salesPlace -> Optional.ofNullable(salesPlace.getComment())
                            .flatMap(comment -> findComment(plannedOrder, comment))
                            .ifPresent(salesPlace::setComment));
        }

        return plannedOrder;
    }

    private Optional<PlannedOrderComment> findComment(PlannedOrder plannedOrder, PlannedOrderComment comment) {
        return plannedOrder.getComments()
                .stream()
                .filter(p -> p.equals(comment))
                .findFirst();
    }
}
