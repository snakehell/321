package com.icicall.lukoil.superproject.application.shippingdocuments.freightcosts;

import com.icicall.lukoil.superproject.application.planbatches.PlanBatchToExportFreightCostsQuery;
import com.icicall.lukoil.superproject.application.requests.IntegrationRequestService;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocumentFieldHandler;
import com.icicall.lukoil.superproject.application.shippingdocuments.ShippingDocuments;
import com.icicall.lukoil.superproject.application.transshipmentacts.PlanBatchReceiptVolumeCalculationQuery;
import com.icicall.lukoil.superproject.common.integration.requests.DataFlow;
import com.icicall.lukoil.superproject.common.utils.RequestStatus;
import com.icicall.lukoil.superproject.common.web.ExportEntity;
import com.icicall.lukoil.superproject.common.web.planbatches.TransshipmentActsFreightCostInfo;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.FreightCost;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ServicePayment;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocument;
import com.icicall.lukoil.superproject.domain.main.shippingdocuments.ShippingDocumentIntegrationRequestStatus;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.utils.BigDecimalUtils.isEqual;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FreightCostService {

    FreightCosts freightCosts;
    ShippingDocuments shippingDocuments;
    IntegrationRequestService integrationRequestService;
    PlanBatchToExportFreightCostsQuery planBatchToExportFreightCostsQuery;
    PlanBatchReceiptVolumeCalculationQuery planBatchReceiptVolumeCalculationQuery;
    ShippingDocumentFieldHandler shippingDocumentFieldHandler;

    @Transactional
    public void updateExternalCode(UUID servicePaymentId, String externalCode) {
        //TODO: check message order
        Optional<FreightCost> found = freightCosts.findByServicePaymentId(servicePaymentId);
        if (found.isPresent()) {
            FreightCost freightCost = found.get();
            freightCost.setExternalCode(externalCode);
            freightCosts.add(freightCost);
        } else {
            log.error("Missing freight costs for service payment id {}", servicePaymentId);
        }
    }

    @Transactional
    public RequestStatus deleteFreightCosts(@NonNull UUID shippingDocumentId) {
        ShippingDocument shippingDocument = shippingDocuments.get(shippingDocumentId);

        if (shippingDocument == null) {
            return RequestStatus.builder().buildFailure("unableToFindDocument");
        }

        boolean externalLinkedDocumentsExist = freightCosts.checkFreightCostsExternalLinkedDocumentsExist(
                shippingDocumentId, false);

        if (externalLinkedDocumentsExist) {
            return RequestStatus.builder()
                    .withMessage("freightCostsExternalLinkedDocumentsExist",
                            List.of(shippingDocument.getRouteTelegramNumber()))
                    .failure()
                    .build();
        }

        Collection<FreightCost> existedFreightCosts = freightCosts.findBy(shippingDocumentId);

        if (existedFreightCosts.isEmpty()) {
            if (shippingDocument.getClosureQuantity() != null) {
                Optional<BigDecimal> closureQuantity = shippingDocumentFieldHandler.defineQuantityOut(shippingDocument);

                if (closureQuantity.isEmpty()) {
                    log.error("Shipping document {} (plan batch {}) have no service quantities",
                            shippingDocument.getId(),
                            shippingDocument.getPlanBatch().getId());
                } else {
                    existedFreightCosts = calculateFreightCosts(shippingDocument,
                            closureQuantity.get(),
                            shippingDocument.isDeleted());
                }
            }
        }

        existedFreightCosts.forEach(f -> {
            f.setDeleted(true);
            freightCosts.add(f);
        });

        if (!existedFreightCosts.isEmpty()) {
            exportFreightCosts(shippingDocumentId);
        }

        return RequestStatus.builder().buildSuccess();
    }

    @Transactional
    public RequestStatus recalculateFreightCosts(Integer planBatchId) {
        Optional<ShippingDocument> foundShippingDocument = planBatchToExportFreightCostsQuery.perform(planBatchId);
        if (foundShippingDocument.isEmpty()) {
            return RequestStatus.builder().buildFailure("freightCostsExportConditionsAreNotFollowed");
        }

        ShippingDocument shippingDocument = foundShippingDocument.get();

        BigDecimal closureQuantity = planBatchReceiptVolumeCalculationQuery.perform(planBatchId, false)
                .getReceiptVolumeValues();

        if (closureQuantity == null) {
            log.error("Plan batch {} have no receipt volume", planBatchId);
            //TODO: add appropriate message
            return RequestStatus.builder().buildFailure("freightCostsExportConditionsAreNotFollowed");
        }

        calculateFreightCosts(shippingDocument, closureQuantity, false)
                .forEach(freightCosts::add);

        exportFreightCosts(shippingDocument.getId());

        return RequestStatus.builder().buildSuccess();
    }

    @Transactional(readOnly = true)
    public RequestStatus checkFreightCostsInfo(Integer planBatchId) {
        val requestStatus = RequestStatus.builder();
        TransshipmentActsFreightCostInfo freightCostInfo =
                planBatchReceiptVolumeCalculationQuery.perform(planBatchId, true);

        if (!isEqual(freightCostInfo.getReceiptVolumeValues(), freightCostInfo.getRouteTelegramQuantityOut(), false)) {
            requestStatus.withMessage("sumOfTheMassesNotEqualsToTheMassOfTheQuantityOutFromTheRouteOrder",
                    List.of(freightCostInfo.getRouteTelegramNumber()));
        }

        if (Boolean.TRUE.equals(freightCostInfo.getDraftActsExist())) {
            requestStatus.withMessage("thereAreDraftTransshipmentActs",
                    List.of(freightCostInfo.getRouteTelegramNumber()));
        }

        return requestStatus.buildSuccess();
    }

    @Transactional
    public void calculateFreightCosts(ShippingDocument shippingDocument) {
        Optional<BigDecimal> closureQuantity = shippingDocumentFieldHandler.defineQuantityOut(shippingDocument);

        if (closureQuantity.isEmpty()) {
            log.error("Shipping document {} (plan batch {}) have no service quantities",
                    shippingDocument.getId(),
                    shippingDocument.getPlanBatch().getId());
        } else {
            calculateFreightCosts(shippingDocument, closureQuantity.get(), false)
                    .forEach(freightCosts::add);
            exportFreightCosts(shippingDocument.getId());
        }
    }

    private Collection<FreightCost> calculateFreightCosts(@NonNull ShippingDocument shippingDocument,
                                                          @NonNull BigDecimal closureQuantity,
                                                          boolean ignoreDeletedServicePayments) {
        Optional<BigDecimal> quantityOut = shippingDocumentFieldHandler.defineQuantityOut(shippingDocument);

        if (quantityOut.isEmpty()) {
            log.error("Shipping document {} (plan batch {}) have no service quantities",
                    shippingDocument.getId(),
                    shippingDocument.getPlanBatch().getId());
            return Collections.emptyList();
        }

        Collection<FreightCost> existedFreightCosts = freightCosts.findBy(shippingDocument.getId());

        boolean allExistedDeleted = !existedFreightCosts.isEmpty()
                && existedFreightCosts.stream().allMatch(FreightCost::isDeleted);

        BigDecimal completionRate = closureQuantity.divide(quantityOut.get(), 100, RoundingMode.HALF_UP);

        Collection<FreightCost> recalculatedFreightCosts = shippingDocument.getServices()
                .stream()
                .flatMap(i -> i.getPayments().stream())
                .filter(i -> Objects.requireNonNullElse(i.getPaymentSum(), BigDecimal.ZERO).signum() != 0)
                .map(i -> {
                    FreightCost found = findFreightCost(existedFreightCosts, i, ignoreDeletedServicePayments);
                    if (found != null) {
                        fillFreightCost(found, shippingDocument, i, completionRate);
                    }
                    return found;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (allExistedDeleted) {
            for (FreightCost freightCost : existedFreightCosts) {
                if (!recalculatedFreightCosts.contains(freightCost)) {
                    freightCosts.remove(freightCost);
                }
            }
        }

        return recalculatedFreightCosts;
    }

    private FreightCost findFreightCost(Collection<FreightCost> freightCosts,
                                        ServicePayment servicePayment,
                                        boolean ignoreDeletedServicePayments) {
        if (freightCosts.isEmpty() && servicePayment.isDeleted()) {
            if (ignoreDeletedServicePayments) {
                return new FreightCost();
            }
            return null;
        }

        Optional<FreightCost> found = freightCosts.stream()
                .filter(f -> Objects.equals(f.getServicePayment(), servicePayment))
                .findFirst();
        if (found.isEmpty()) {
            if (servicePayment.isDeleted()) {
                return null;
            }
            return new FreightCost();
        }

        return found.get();
    }

    private void fillFreightCost(FreightCost freightCost,
                                 ShippingDocument shippingDocument,
                                 ServicePayment servicePayment,
                                 BigDecimal completionRate) {
        freightCost.setPlanBatch(shippingDocument.getPlanBatch());
        freightCost.setShippingDocument(shippingDocument);
        freightCost.setServicePayment(servicePayment);
        freightCost.setQuantityIn(calculateCompletion(servicePayment.getQuantityIn(), completionRate));
        freightCost.setQuantityOut(calculateCompletion(servicePayment.getQuantityOut(), completionRate));
        freightCost.setCurrency(servicePayment.getCurrency());
        freightCost.setPaymentSum(servicePayment.getPaymentSum());
        freightCost.setTaxSum(servicePayment.getTaxSum());
        freightCost.setTaxRate(servicePayment.getTaxRate());
        freightCost.setTariff(shippingDocumentFieldHandler.calcTariff(servicePayment));
        freightCost.setHeadLossCalculated(servicePayment.isHeadLossCalculated());
        freightCost.setDeleted(servicePayment.isDeleted());
    }

    //TODO: add integration version
    private void exportFreightCosts(@NotNull UUID shippingDocumentId) {
        integrationRequestService.post(DataFlow.FREIGHT_COSTS,
                new ExportEntity() {
                    @Override
                    public String getEntityId() {
                        return shippingDocumentId.toString();
                    }

                    @Override
                    public Instant getEntityIntegrationVersion() {
                        return null;
                    }
                },
                ShippingDocumentIntegrationRequestStatus::new);
    }

    private BigDecimal calculateCompletion(@NonNull BigDecimal quantity, @NonNull BigDecimal completionRate) {
        return quantity.multiply(completionRate).setScale(3, RoundingMode.HALF_UP);
    }
}
