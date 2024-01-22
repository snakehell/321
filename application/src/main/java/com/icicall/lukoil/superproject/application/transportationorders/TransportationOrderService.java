package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchMapper;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.requests.IntegrationResponseProcessableCheckQuery;
import com.icicall.lukoil.superproject.application.requests.RequestedEntitiesFindQuery;
import com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements.TransportationOrderPlacementConfig;
import com.icicall.lukoil.superproject.application.uploads.SaveUploadedFileEvent;
import com.icicall.lukoil.superproject.common.contracts.ContractDto;
import com.icicall.lukoil.superproject.common.uploads.UploadDocumentDto;
import com.icicall.lukoil.superproject.common.utils.DateUtils;
import com.icicall.lukoil.superproject.common.web.cargomovement.CargoType;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequest;
import com.icicall.lukoil.superproject.domain.main.requests.IntegrationRequestResponse;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;

import static com.icicall.lukoil.superproject.common.utils.DateUtils.DatePattern.YY;
import static java.util.stream.Collectors.toList;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderService {
    RequestedEntitiesFindQuery<TransportationOrder> requestedEntitiesFindQuery;
    IntegrationResponseProcessableCheckQuery<TransportationOrder> integrationResponseProcessableCheckQuery;
    MultipleTransportationOrderWithPreviousChangeNumberFindQuery multipleOrderWithPreviousChangeNumberFindQuery;
    TransportationOrders transportationOrders;
    TransportationOrderMapper transportationOrderMapper;
    PlanBatchService planBatchService;
    PlanBatchMapper planBatchMapper;
    ApplicationEventPublisher publisher;

    public Collection<TransportationOrder> getRequestedEntities(@NonNull UUID integrationRequestId) {
        return requestedEntitiesFindQuery.perform(integrationRequestId);
    }

    public List<TransportationOrderDto> getAll(@NonNull TransportationOrderSearchCriteria searchCriteria) {
        return transportationOrders.getAll(searchCriteria)
                .stream()
                .map(transportationOrderMapper::mapToDto)
                .collect(toList());
    }

    public TransportationOrderDto get(UUID id) {
        return transportationOrderMapper.mapToDto(transportationOrders.get(id));
    }

    public Optional<TransportationOrder> findByCode(String code) {
        TransportationOrderSearchCriteria searchCriteria = TransportationOrderSearchCriteria.builder()
                .code(code)
                .build();
        return transportationOrders.find(searchCriteria);
    }

    public Optional<TransportationOrder> findByNumber(String number) {
        TransportationOrderSearchCriteria searchCriteria = TransportationOrderSearchCriteria.builder()
                .number(number)
                .build();
        return transportationOrders.find(searchCriteria);
    }

    public Optional<TransportationOrder> find(TransportationOrderSearchCriteria searchCriteria) {
        return transportationOrders.find(searchCriteria);
    }

    @Transactional
    public TransportationOrder save(TransportationOrderDto transportationOrder) {
        PlanBatchDto planBatch = transportationOrder.getPlanBatch();

        var transportationOrderEntity = transportationOrderMapper.mapToEntity(transportationOrder);
        var planBatchEntity = planBatchMapper.mapToEntity(planBatch);

        transportationOrderEntity.setPlanBatch(planBatchEntity);

        var savedTransportationOrder = save(transportationOrderEntity);

        planBatchEntity.setTransportationOrder(savedTransportationOrder);
        planBatchService.save(planBatchEntity);

        return savedTransportationOrder;
    }

    @Transactional
    public void save(List<TransportationOrderDto> orders,
                     TransportationOrderPlacementConfig placementConfig) {
        TransportationOrder saved = null;
        LocalDate outgoingDate = LocalDate.now();
        Optional<Integer> nextChangeNumberForMultipleCorrectionOpt = placementConfig.isMultipleCorrection()
                ? findNextChangeNumberWithinMultipleCorrection(orders)
                : Optional.empty();

        for (TransportationOrderDto transportationOrder : orders) {
            PlanBatchDto planBatch = transportationOrder.getPlanBatch();

            if (placementConfig.isCreation()) {
                int serialNumber = saved != null
                        ? saved.getSerialNumber() + 1
                        : getNextSerialNumber(planBatch.getTransportationContract().getId());

                transportationOrder.setSerialNumber(serialNumber);
                transportationOrder.setNumber(generateNumber(planBatch, serialNumber,
                        placementConfig.getTransportationOrderPlacementBundle()));

                Integer outgoingNumber = saved != null
                        ? saved.getOutgoingNumber()
                        : getNextOutgoingNumber(planBatch.getCargoType());

                transportationOrder.setOutgoingNumber(outgoingNumber);
                transportationOrder.setOutgoingNumberDate(outgoingDate);
            } else if (placementConfig.isMultipleCorrection()) {
                nextChangeNumberForMultipleCorrectionOpt.ifPresentOrElse(transportationOrder::setChangeNumber,
                        () -> {
                        throw new NoSuchElementException(String.format(
                                "No change number found with outgoing number %s and shipping period %s",
                                transportationOrder.getOutgoingNumber(), transportationOrder.getShippingPeriod()));
                        });
            }

            saved = save(transportationOrder);
        }
    }

    @Transactional
    public TransportationOrder save(TransportationOrder transportationOrder) {
        return transportationOrders.add(transportationOrder);
    }

    private Optional<Integer> findNextChangeNumberWithinMultipleCorrection(List<TransportationOrderDto> orders) {
        var order = orders.stream()
                .findAny()
                .orElseThrow(() -> new IllegalStateException("Empty transportation orders"));

        Integer outgoingNumber = order.getOutgoingNumber();
        LocalDate shippingPeriod = order.getShippingPeriod().atDay(1);

        return transportationOrders.findMaxChangeNumberFromRelatedOrder(outgoingNumber, shippingPeriod)
                        .map(changeNumber -> changeNumber + 1);
    }

    private String generateNumber(PlanBatchDto planBatch,
                                  int serialNumber,
                                  ResourceBundle transportationOrderPlacementBundle) {
        String cargoType = planBatch.getCargoType() == CargoType.OIL
                ? transportationOrderPlacementBundle.getString("oilShort")
                : transportationOrderPlacementBundle.getString("oilProductShort");

        ContractDto transportationContract = planBatch.getTransportationContract();
        String lastTwoDigitsOfYear = DateUtils.getDateFormatter(YY).format(transportationContract.getStartDate());
        String contractNumber = transportationContract.getFullNumber();

        String lastThreeDigitContractNumber = contractNumber.substring(
                Math.max(0, contractNumber.length() - 3));

        return String.format("%s%s%s-%05d", cargoType, lastTwoDigitsOfYear, lastThreeDigitContractNumber, serialNumber);
    }

    private int getNextSerialNumber(UUID transportationContractId) {
        return transportationOrders.getNextSerialNumber(transportationContractId);
    }

    private int getNextOutgoingNumber(CargoType cargoType) {
        return transportationOrders.getNextOutgoingNumber(cargoType);
    }

    public Optional<TransportationOrderDto> findLastLinkedTransportationOrder(@NonNull Integer planBatchId) {
        return transportationOrders.findLastLinkedTransportationOrder(planBatchId)
                .map(transportationOrderMapper::mapToDto);
    }

    @Transactional
    public void updateExternalCode(UUID id, String externalCode) {
        //TODO: check message order
        TransportationOrder transportationOrder = transportationOrders.get(id);
        if (transportationOrder != null) {
            transportationOrder.setRouteTelegramExternalCode(externalCode);
            transportationOrders.add(transportationOrder);
        }
    }

    @Transactional
    public void importPlacedTransportationOrders(List<TransportationOrderDto> placedOrders,
                                                 UploadDocumentDto uploadDocument) {
        publisher.publishEvent(new SaveUploadedFileEvent(uploadDocument));

        updateTransportationOrdersHeaderId(placedOrders, uploadDocument.getHeader().getId());
    }

    private void updateTransportationOrdersHeaderId(List<TransportationOrderDto> placedOrders, UUID headerId) {
        placedOrders.stream()
                .peek(order -> order.setUploadDocumentHeaderId(headerId))
                .forEach(this::save);
    }

    public boolean isIntegrationRequestResponseProcessable(IntegrationRequest integrationRequest,
                                                           IntegrationRequestResponse response) {
        return integrationResponseProcessableCheckQuery.perform(
                integrationRequest, response.getEntityId(), response.getMessageTimestamp());
    }

    public TransportationOrder getTransportationOrderFor(@NonNull String servicePaymentId) {
        return transportationOrders.findTransportationOrderBy(servicePaymentId)
                .orElseThrow(() -> new NoSuchElementException("Unknown service payment id " + servicePaymentId));
    }

    /**
     * Поиск заказа с предпоследним номером изменения в рамках всех заказов,
     * входящих во множественную выгрузку при его формировании.<br>
     *<br>
     * Требуется для того, чтобы в выгружаемом документе иметь возможность указать предпоследний исходящий номер заказа,
     * поскольку в {@link TransportationOrderDto} поле {@code previousTransportationOrder}
     * является предыдущей версией по серийному номеру, а по факту последний корректировочный заказ
     * для множественного типа может иметь другой серийный номер, т.к. сделан для другой ПП,
     * поэтому требуется делать запрос в БД.
     *
     * @param outgoingNumber Номер исходящего письма (одинаковый для всех заказов)
     * @return Транспортный заказ, входящий во множественную выгрузку с предпоследним номером изменения,
     *         иначе {@link Optional#empty()}.
     */
    public Optional<TransportationOrderDto> findOrderWithPreviousChangeNumberByOutgoingNumber(
            @NonNull Integer outgoingNumber) {
        return multipleOrderWithPreviousChangeNumberFindQuery.perform(outgoingNumber);
    }
}
