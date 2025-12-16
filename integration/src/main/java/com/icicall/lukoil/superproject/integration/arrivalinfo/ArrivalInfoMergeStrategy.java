package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.arrivalinfo.ArrivalInfoContent;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransportEventDatesIntegrationService;
import com.icicall.lukoil.superproject.common.transportevents.TransportEventDatesRelation;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.integration.utils.EntityUtils;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.ResourceBundle;

import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArrivalInfoMergeStrategy implements DtoMergeStrategy<ArrivalInfoDto, Collection<ArrivalInfoContent>> {
    RouteNodeService routeNodeService;
    TransportEventDatesIntegrationService transportEventDatesIntegrationService;
    ResourceBundle messagesBundle;

    @Override
    public void merge(ArrivalInfoDto dto,
                      Collection<ArrivalInfoContent> entities,
                      Status.Builder<Collection<ArrivalInfoContent>> status) {
        val dateTimeFormatter = DateUtils.getDateFormatter();
        val found = new Found();

        EntityUtils.setFieldValue(ArrivalInfoDto.Fields.arrivalLocationCode,
                dto.getArrivalLocationCode(),
                routeNodeService::findByKnote,
                true,
                found::setArrivalPoint,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(ArrivalInfoDto.Fields.expLocationCode,
                dto.getExpLocationCode(),
                routeNodeService::findByKnote,
                false,
                found::setForwardingTerminationPoint,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(ArrivalInfoDto.Fields.borderCrossingLocationCode,
                dto.getBorderCrossingLocationCode(),
                routeNodeService::findByKnote,
                false,
                found::setBorderCrossingPoint,
                status,
                messagesBundle);

        if (CollectionUtils.isEmpty(entities)) {
            status.addValidationError("entities",
                    format(messagesBundle.getString("missingDataByArrivalInfoParams"),
                            dateTimeFormatter.format(dto.getWaybillDate()),
                            dto.getWaybillNumber(),
                            dto.getVehicleNumber()));
        }

        if (status.hasErrors()) {
            return;
        }

        entities.forEach(entity -> {
            boolean arrivalDateUpdated = entity.updateArrivalDate(dto.getArrivalDate());
            boolean arrivalPointUpdated = entity.updateArrivalPoint(found.getArrivalPoint());
            boolean forwardingTerminationDateUpdated = entity.updateForwardingTerminationDate(dto.getExpDate());
            boolean forwardingTerminationPointUpdated =
                    entity.updateForwardingTerminationPoint(found.getForwardingTerminationPoint());
            boolean borderCrossingDateUpdated = entity.updateBorderCrossingDate(dto.getBorderCrossingDate());
            boolean borderCrossingPointUpdated = entity.updateBorderCrossingPoint(found.getBorderCrossingPoint());

            boolean transportEventsUpdated = arrivalDateUpdated
                    || arrivalPointUpdated
                    || forwardingTerminationDateUpdated
                    || forwardingTerminationPointUpdated
                    || borderCrossingDateUpdated
                    || borderCrossingPointUpdated;

            if (transportEventsUpdated && transportEventDatesIntegrationService.isValidTransportEventDates(entity)) {
                entity.requestTransportEventDatesExport();
            }

            if (entity.isDeleted()) {
                String message = format(messagesBundle.getString("deletedDataByArrivalInfoParams"),
                        dateTimeFormatter.format(dto.getWaybillDate()),
                        dto.getWaybillNumber(),
                        dto.getVehicleNumber(),
                        getArrivalInfoContentDescription(entity.getTransportEventDatesRelation()));
                status.addWarning(message);
            }
        });
    }

    private String getArrivalInfoContentDescription(TransportEventDatesRelation transportEventDatesRelation) {
        return switch (transportEventDatesRelation) {
            case SHIPMENT -> messagesBundle.getString("shipmentArrivalInfoContent");
            case TRANSSHIPMENT_ACT -> messagesBundle.getString("transshipmentActArrivalInfoContent");
        };
    }

    @Data
    private static class Found {
        RouteNode arrivalPoint;
        RouteNode forwardingTerminationPoint;
        RouteNode borderCrossingPoint;
    }
}
