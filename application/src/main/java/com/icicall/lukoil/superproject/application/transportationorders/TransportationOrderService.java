package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderService {
    MultipleTransportationOrderWithLastChangeNumberFindQuery multipleOrderWithLastChangeNumberFindQuery;
    TransportationOrders transportationOrders;
    TransportationOrderMapper transportationOrderMapper;
    PlanBatches planBatches;
    PlanBatchService planBatchService;

    public List<TransportationOrderDto> getAll(@NonNull TransportationOrderSearchCriteria searchCriteria) {
        return transportationOrders.getAll(searchCriteria)
                .stream()
                .map(transportationOrderMapper::mapToDto)
                .collect(toList());
    }

    public Optional<TransportationOrder> findByNumber(String number) {
        TransportationOrderSearchCriteria searchCriteria = TransportationOrderSearchCriteria.builder()
                .number(number)
                .build();
        return transportationOrders.find(searchCriteria);
    }

    /**
     * Метод позволяет сохранить размещенный Заказ.
     * Используется в рамках множественного заказа и при обновлении ссылки на uploadDocumentHeaderId.
     * @param transportationOrder Сохраняемый заказ
     * @return Сущность сохраненного Транспортного заказа
     */
    @Transactional
    public TransportationOrder save(TransportationOrderDto transportationOrder) {
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();

        var transportationOrderEntity = transportationOrderMapper.mapToEntity(transportationOrder);
        var planBatchEntity = planBatches.get(planBatch.getId());

        transportationOrderEntity.setPlanBatch(planBatchEntity);

        var savedTransportationOrder = save(transportationOrderEntity);

        planBatchEntity.setTransportationOrder(savedTransportationOrder);

        return savedTransportationOrder;
    }

    /**
     * Метод позволяет сохранить транспортный заказ вместе с ПП,
     * где операция записи ПП будет включать доп. обработки, интеграцию.
     * Используется в рамках единичного заказа, поскольку операция инициируется в редакторе ПП.
     * @param transportationOrder Сохраняемый заказ
     * @param tankerloadPositions Танкерные номинации из редактора ПП
     * @return Сущность сохраненного Транспортного заказа
     */
    @Transactional
    public TransportationOrder save(TransportationOrderDto transportationOrder,
                                    List<TankerloadPositionDto> tankerloadPositions) {
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();

        var transportationOrderEntity = transportationOrderMapper.mapToEntity(transportationOrder);

        // Требуется взять текущее состояние ПП из БД, поскольку если взять актуальное состояние ПП из редактора,
        // то операция записи Заказа запишет также новые данные в ПП, а нам нужно обновить только ссылку на ПП в Заказе.
        var planBatchEntity = planBatches.get(planBatch.getId());

        transportationOrderEntity.setPlanBatch(planBatchEntity);

        var savedTransportationOrder = save(transportationOrderEntity);

        planBatch.setTransportationOrder(transportationOrder);

        planBatchService.save(planBatch, tankerloadPositions);

        return savedTransportationOrder;
    }

    @Transactional
    public TransportationOrder save(TransportationOrder transportationOrder) {
        return transportationOrders.add(transportationOrder);
    }

    /**
     * Метод позволяет получить следующий номер изменения для корректирующихся заказов в рамках Множественного заказа.
     * @param orders Корректирующиеся заказы.
     * @return Максимальный номер изменения + 1, если по переданным параметрам был найден крайний номер изменения заказа
     */
    public Optional<Integer> findNextChangeNumberWithinMultipleCorrection(List<TransportationOrderDto> orders) {
        var order = orders.stream()
                .findAny()
                .orElseThrow(() -> new IllegalStateException("Empty transportation orders"));

        Integer outgoingNumber = order.getOutgoingNumber();
        UUID transportationContractId = order.getTransportationContract().getId();

        return transportationOrders.findMaxChangeNumberWithinMultipleOrder(outgoingNumber, transportationContractId)
                        .map(changeNumber -> changeNumber + 1);
    }

    public int getNextSerialNumber(@NonNull UUID transportationContractId) {
        return transportationOrders.getNextSerialNumber(transportationContractId);
    }

    public Optional<TransportationOrderDto> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        return transportationOrders.findLastLinkedTransportationOrder(planBatchId)
                .map(transportationOrderMapper::mapToDto);
    }

    /**
     * Поиск заказа с последним номером изменения в рамках всех заказов,
     * входящих во множественную выгрузку при его формировании.<br>
     *<br>
     * Требуется для того, чтобы в выгружаемом документе иметь возможность указать последний исходящий номер заказа,
     * поскольку в {@link TransportationOrderDto} поле {@code previousTransportationOrder}
     * является предыдущей версией по серийному номеру, а по факту последний корректировочный заказ
     * для множественного типа может иметь другой серийный номер, т.к. сделан для другой ПП,
     * поэтому требуется делать запрос в БД.
     *
     * @param outgoingNumber Номер исходящего письма (одинаковый для всех заказов)
     * @param transportationContractId ID договора на транспортировку
     * @return Транспортный заказ, входящий во множественную выгрузку с последним номером изменения,
     *         иначе {@link Optional#empty()}.
     */
    public Optional<TransportationOrderDto> findTransportationOrderWithPreviousChangeNumberBy(
            @NonNull Integer outgoingNumber, @NonNull UUID transportationContractId) {
        return multipleOrderWithLastChangeNumberFindQuery.perform(outgoingNumber, transportationContractId);
    }

    @Transactional
    public RequestStatus transferTransportationOrder(Integer previousPlanBatchId,
                                                     Integer targetPlanBatchId) {
        val requestStatusBuilder = RequestStatus.builder();

        TransportationOrderSearchCriteria previousPlanBatchSearchCriteria = TransportationOrderSearchCriteria.builder()
                .planBatchId(previousPlanBatchId)
                .build();

        val previousPlanBatchTransportationOrders = transportationOrders.getAll(previousPlanBatchSearchCriteria);

        TransportationOrderSearchCriteria targetPlanBatchSearchCriteria = TransportationOrderSearchCriteria.builder()
                .planBatchId(targetPlanBatchId)
                .build();

        val targetPlanBatchTransportationOrders = transportationOrders.getAll(targetPlanBatchSearchCriteria);

        if (CollectionUtils.isEmpty(previousPlanBatchTransportationOrders)
                || !CollectionUtils.isEmpty(targetPlanBatchTransportationOrders)) {
            return requestStatusBuilder.buildFailure("recordAlreadyChanged");
        }

        PlanBatch previousPlanBatch = planBatches.get(previousPlanBatchId);
        PlanBatch targetPlanBatch = planBatches.get(targetPlanBatchId);

        targetPlanBatch.setTransportationOrder(previousPlanBatch.getTransportationOrder());
        targetPlanBatch.setTransportationOrderAuthorityDocument(
                previousPlanBatch.getTransportationOrderAuthorityDocument());
        targetPlanBatch.setRefineryConfirmationAuthorityDocument(
                previousPlanBatch.getRefineryConfirmationAuthorityDocument());

        previousPlanBatch.setTransportationOrder(null);
        previousPlanBatch.setTransportationOrderAuthorityDocument(null);
        previousPlanBatch.setRefineryConfirmationAuthorityDocument(null);

        previousPlanBatchTransportationOrders.forEach(order -> {
            order.setPlanBatch(targetPlanBatch);
            transportationOrders.add(order);
        });

        planBatches.add(previousPlanBatch);
        planBatches.add(targetPlanBatch);

        return requestStatusBuilder.success().build();
    }
}
