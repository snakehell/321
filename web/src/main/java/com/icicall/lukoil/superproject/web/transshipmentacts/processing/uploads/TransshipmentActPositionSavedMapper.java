package com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads;

import com.icicall.lukoil.superproject.application.inventories.InventoryPositionFullMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.shipments.ShipmentMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActShortMapper;
import com.icicall.lukoil.superproject.common.uploads.UploadResult;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessedAct;
import com.icicall.lukoil.superproject.common.uploads.transshipmentacts.ProcessedActPosition;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActPositionSaved;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.uploads.UploadAct.TransshipmentActSaved;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mapper(uses = {
        TransshipmentActShortMapper.class,
        ShipmentMapper.class,
        PlanBatchMapper.class,
        TankerloadPositionMapper.class,
        InventoryPositionFullMapper.class
})
public interface TransshipmentActPositionSavedMapper {

    default List<ProcessedActPosition> map(UploadAct source,
                                           Function<UploadResult.Message, String> messageConverter) {
        return source.getSaved()
                .stream()
                .flatMap(s -> {
                    ProcessedAct processedAct = toProcessedAct(s);
                    s.getImportStatus()
                            .getMessages()
                            .stream()
                            .sorted(Comparator.comparing(UploadResult.Message::getType).reversed())
                            .map(messageConverter)
                            .distinct()
                            .forEach(m -> processedAct.getMessages().add(m));

                    return s.getPositions()
                            .stream()
                            .map(p -> toProcessedActPosition(p, processedAct));
                })
                .collect(Collectors.toList());
    }

    ProcessedAct toProcessedAct(TransshipmentActSaved actSaved);

    @Mapping(target = "id", source = "transshipmentActPositionSaved.id")
    @Mapping(target = "act", source = "processedAct")
    ProcessedActPosition toProcessedActPosition(TransshipmentActPositionSaved transshipmentActPositionSaved,
                                                ProcessedAct processedAct);
}
