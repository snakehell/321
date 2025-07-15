package com.icicall.lukoil.superproject.integration.arrivalinfo;

import com.icicall.ideal.integrator.importer.api.DtoMergeStrategy;
import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.routenodes.RouteNodeService;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import com.icicall.lukoil.superproject.domain.main.routenodes.RouteNode;
import com.icicall.lukoil.superproject.domain.main.utils.ArrivalInfoContent;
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

import static com.icicall.lukoil.superproject.integration.utils.Constants.ROUTE_NODE_KNOTE_RAILWAY_PREFIX;
import static java.text.MessageFormat.format;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArrivalInfoMergeStrategy implements DtoMergeStrategy<ArrivalInfoDto, Collection<ArrivalInfoContent>> {
    RouteNodeService routeNodeService;
    ResourceBundle messagesBundle;

    @Override
    public void merge(ArrivalInfoDto dto,
                      Collection<ArrivalInfoContent> entities,
                      Status.Builder<Collection<ArrivalInfoContent>> status) {
        val found = new Found();

        EntityUtils.setFieldValue(ArrivalInfoDto.Fields.arrivalLocationCode,
                formatCode(dto.getArrivalLocationCode()),
                routeNodeService::findByKnote,
                true,
                found::setForwardingTerminationPoint,
                status,
                messagesBundle);

        EntityUtils.setFieldValue(ArrivalInfoDto.Fields.borderCrossingLocationCode,
                formatCode(dto.getBorderCrossingLocationCode()),
                routeNodeService::findByKnote,
                dto.getBorderCrossingDate() != null,
                found::setArrivalPoint,
                status,
                messagesBundle);

        if (CollectionUtils.isEmpty(entities)) {
            status.addValidationError("entities",
                    format(messagesBundle.getString("missingDataByArrivalInfoParams"),
                            dto.getWaybillDate(),
                            dto.getWaybillNumber(),
                            dto.getVehicleNumber()));
        }

        if (status.hasErrors()) {
            return;
        }

        entities.forEach(entity -> {
            entity.setArrivalDate(dto.getBorderCrossingDate());
            entity.setForwardingTerminationDate(dto.getArrivalDate());
            entity.setArrivalPoint(found.getArrivalPoint());
            entity.setForwardingTerminationPoint(found.getForwardingTerminationPoint());
        });
    }

    private String formatCode(String code) {
        if (StringUtils.isBlank(code)) {
            return "";
        }
        return ROUTE_NODE_KNOTE_RAILWAY_PREFIX + code.strip();
    }

    @Data
    private static class Found {
        RouteNode arrivalPoint;
        RouteNode forwardingTerminationPoint;
    }
}
