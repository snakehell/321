package com.icicall.lukoil.superproject.web.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderCommentDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.ProducerRouteNodeDto;
import com.icicall.lukoil.superproject.common.web.plannedorders.SettingSalesPlaceDto;
import com.icicall.lukoil.superproject.web.CopyAsNew;
import com.icicall.lukoil.superproject.web.CopyStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper
public abstract class SettingSalesPlaceCopyStrategy implements CopyStrategy<SettingSalesPlaceDto> {

    @Override
    @Mapping(target = "producerRouteNode",
             source = "producerRouteNode",
             qualifiedByName = "PRODUCER_ROUTE_NODE_EXTRACT_METHOD")
    @Mapping(target = "comment", source = "comment", qualifiedByName = "COMMENT_EXTRACT_METHOD")
    public abstract SettingSalesPlaceDto copy(SettingSalesPlaceDto source);

    @CopyAsNew
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "producerRouteNode",
             source = "producerRouteNode",
             qualifiedByName = "NEW_PRODUCER_ROUTE_NODE_EXTRACT_METHOD")
    @Mapping(target = "comment", source = "comment", qualifiedByName = "NEW_COMMENT_EXTRACT_METHOD")
    public abstract SettingSalesPlaceDto copyAsNew(SettingSalesPlaceDto source);

    @Named("PRODUCER_ROUTE_NODE_EXTRACT_METHOD")
    ProducerRouteNodeDto extractProducerRouteNode(ProducerRouteNodeDto producerRouteNode) {
        if (producerRouteNode == null) {
            return null;
        }

        return ProducerRouteNodeDto.builder()
                .id(producerRouteNode.getId())
                .producerRouteNodeGroupKey(producerRouteNode.getProducerRouteNodeGroupKey())
                .departurePoint(producerRouteNode.getDeparturePoint())
                .selected(producerRouteNode.isSelected())
                .sortNumber(producerRouteNode.getSortNumber())
                .endOfThePeriodRemainsEqualZero(producerRouteNode.isEndOfThePeriodRemainsEqualZero())
                .producer(producerRouteNode.getProducer())
                .build();
    }

    @Named("NEW_PRODUCER_ROUTE_NODE_EXTRACT_METHOD")
    ProducerRouteNodeDto extractProducerRouteNodeAsNew(ProducerRouteNodeDto producerRouteNode) {
        if (producerRouteNode == null) {
            return null;
        }

        return ProducerRouteNodeDto.builder()
                .departurePoint(producerRouteNode.getDeparturePoint())
                .producer(producerRouteNode.getProducer())
                .build();
    }

    @Named("COMMENT_EXTRACT_METHOD")
    PlannedOrderCommentDto extractComment(PlannedOrderCommentDto comment) {
        if (comment == null) {
            return null;
        }

        return PlannedOrderCommentDto.builder()
                .id(comment.getId())
                .sortNumber(comment.getSortNumber())
                .comment(comment.getComment())
                .build();
    }

    @Named("NEW_COMMENT_EXTRACT_METHOD")
    PlannedOrderCommentDto extractCommentAsNew(PlannedOrderCommentDto comment) {
        if (comment == null) {
            return null;
        }

        return PlannedOrderCommentDto.builder()
                .sortNumber(comment.getSortNumber())
                .comment(comment.getComment())
                .build();
    }
}
