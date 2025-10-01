package com.icicall.lukoil.superproject.application.transportationorders;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchService;
import com.icicall.lukoil.superproject.application.planbatches.PlanBatches;
import com.icicall.lukoil.superproject.application.planbatches.TransportationOrderDiffersFromPlanBatchQuery;
import com.icicall.lukoil.superproject.application.responsiblepersons.ResponsiblePersons;
import com.icicall.lukoil.superproject.application.responsiblepersons.authorities.AuthorityDocuments;
import com.icicall.lukoil.superproject.common.responsiblepersons.DocumentType;
import com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.materialtechnicalresourcenodes.MaterialTechnicalResourceNodeDto;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonsSearchCriteria;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentSearchCriteria;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadPositionDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderSearchCriteria;
import com.icicall.lukoil.superproject.domain.main.counterparties.Counterparty;
import com.icicall.lukoil.superproject.domain.main.counterparties.Role;
import com.icicall.lukoil.superproject.domain.main.enums.PlanBatchType;
import com.icicall.lukoil.superproject.domain.main.planbatches.PlanBatch;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.ResponsiblePerson;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.Authority;
import com.icicall.lukoil.superproject.domain.main.responsiblepersons.authorities.AuthorityDocument;
import com.icicall.lukoil.superproject.domain.main.transportationorders.TransportationOrder;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority.REFINERY_CONFIRMATION_SIGNATORY;
import static com.icicall.lukoil.superproject.common.responsiblepersons.PrintedFormAuthority.TRANSPORTATION_ORDER_SIGNATORY;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToCollection;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractElementFieldsToStream;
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
    TransportationOrderDiffersFromPlanBatchQuery transportationOrderDiffersFromPlanBatchQuery;
    ResponsiblePersons responsiblePersons;
    AuthorityDocuments authorityDocuments;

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

        TransportationOrder lastTransportationOrder = previousPlanBatchTransportationOrders.stream()
                .max(Comparator.comparing(TransportationOrder::getSerialNumber, Comparator.naturalOrder())
                        .thenComparing(TransportationOrder::getChangeNumber, Comparator.naturalOrder()))
                .get();
        PlanBatch previousPlanBatch = planBatches.get(previousPlanBatchId);
        PlanBatch targetPlanBatch = planBatches.get(targetPlanBatchId);
        boolean isTransportationOrderDifferentFromPlanBatch = transportationOrderDiffersFromPlanBatchQuery.perform(
                targetPlanBatchId, lastTransportationOrder.getId());

        if (!isTransportationOrderDifferentFromPlanBatch) {
            targetPlanBatch.setTransportationOrder(lastTransportationOrder);
        }

        setAuthority(previousPlanBatch, targetPlanBatch, false);
        setAuthority(previousPlanBatch, targetPlanBatch, true);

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

    private void setAuthority(PlanBatch previousPlanBatch,
                              PlanBatch targetPlanBatch,
                              boolean refineryConfirmation) {
        if (refineryConfirmation
                && (targetPlanBatch.getBusinessOperation().getPlanBatchType() != PlanBatchType.AGENT_OIL
                || targetPlanBatch.getSubConsignee() == null
                || !targetPlanBatch.getSubConsignee().getRoles().contains(Role.NPZ))) {

            return;
        }

        PrintedFormAuthority authority = refineryConfirmation
                ? REFINERY_CONFIRMATION_SIGNATORY
                : TRANSPORTATION_ORDER_SIGNATORY;

        Function<PlanBatch, AuthorityDocument> authorityDocumentGetter = refineryConfirmation
                ? PlanBatch::getRefineryConfirmationAuthorityDocument
                : PlanBatch::getTransportationOrderAuthorityDocument;

        Consumer<AuthorityDocument> authorityDocumentSetter = refineryConfirmation
                ? targetPlanBatch::setRefineryConfirmationAuthorityDocument
                : targetPlanBatch::setTransportationOrderAuthorityDocument;

        Function<PlanBatch, Counterparty> counterpartyGetter = refineryConfirmation
                ? PlanBatch::getSubConsignee
                : PlanBatch::getProducer;

        AuthorityDocument previousAuthorityDocument = authorityDocumentGetter.apply(previousPlanBatch);

        Optional.ofNullable(previousAuthorityDocument)
                .map(AuthorityDocument::getAuthority)
                .map(Authority::getResponsiblePerson)
                .filter(signatory -> isValidSignatory(signatory, authority))
                .filter(signatory -> isDocumentAvailable(
                        previousAuthorityDocument, authority, counterpartyGetter.apply(targetPlanBatch), signatory))
                .ifPresent(signatory -> authorityDocumentSetter.accept(previousAuthorityDocument));
    }

    private boolean isValidSignatory(ResponsiblePerson signatory, PrintedFormAuthority authority) {
        return responsiblePersons.getAll(
                        ResponsiblePersonsSearchCriteria.builder()
                                .printedFormAuthority(authority)
                                .build())
                .contains(signatory);
    }

    private boolean isDocumentAvailable(AuthorityDocument authorityDocument,
                                        PrintedFormAuthority authority,
                                        Counterparty counterparty,
                                        ResponsiblePerson signatory) {
        return authorityDocuments.getAll(
                        AuthorityDocumentSearchCriteria.builder()
                                .counterpartyId(counterparty.getId())
                                .printedFormAuthority(authority)
                                .date(LocalDate.now())
                                .responsiblePersonsIds(Set.of(signatory.getId()))
                                .documentType(DocumentType.POWER_OF_ATTORNEY)
                                .build())
                .contains(authorityDocument);
    }

    public Set<String> extractDictionaryCodes(@NonNull Collection<PlanBatchDto> planBatches,
                                              @NonNull ExternalEncodingDictionaryDocumentType type) {
        return switch (type) {
            case PRODUCT -> extractElementFieldsToCollection(planBatches,
                    PlanBatchDto::getMaterial,
                    MaterialTechnicalResourceNodeDto::getCode,
                    HashSet::new);
            case ROUTE_NODE ->
                    Stream.concat(extractElementFieldsToStream(planBatches, PlanBatchDto::getDestinationPoint),
                                    extractElementFieldsToStream(planBatches, PlanBatchDto::getDeparturePoint))
                            .map(RouteNodeDto::getCode)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());
            case COUNTERPARTY ->
                    Stream.concat(extractElementFieldsToStream(planBatches, PlanBatchDto::getConsignee),
                                    extractElementFieldsToStream(planBatches, PlanBatchDto::getSubConsignee))
                            .map(CounterpartyDto::getCode)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());
            default -> Set.of();
        };
    }
}
