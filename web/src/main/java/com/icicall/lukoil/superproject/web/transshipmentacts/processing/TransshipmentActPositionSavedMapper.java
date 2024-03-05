package com.icicall.lukoil.superproject.web.transshipmentacts.processing;

import com.icicall.ideal.integrator.importer.api.Status;
import com.icicall.lukoil.superproject.application.inventories.InventoryPositionMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.shipments.ShipmentMapper;
import com.icicall.lukoil.superproject.application.tankerloads.TankerloadPositionMapper;
import com.icicall.lukoil.superproject.application.transshipmentacts.TransshipmentActShortMapper;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedAct;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActDataProcessingManager.ProcessedActPosition;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActsData.TransshipmentActPositionSaved;
import com.icicall.lukoil.superproject.web.transshipmentacts.processing.TransshipmentActsData.TransshipmentActSaved;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mapper(uses = {
        TransshipmentActShortMapper.class,
        ShipmentMapper.class,
        PlanBatchMapper.class,
        TankerloadPositionMapper.class,
        InventoryPositionMapper.class,
})
public interface TransshipmentActPositionSavedMapper {

    default List<ProcessedActPosition> map(TransshipmentActsData source,
                                           Function<Status.Message, String> messageConverter) {
        return source.getSaved()
                .stream()
                .flatMap(s -> {
                    ProcessedAct processedAct = toProcessedAct(s);
                    s.getImportStatus()
                            .getMessages()
                            .stream()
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
