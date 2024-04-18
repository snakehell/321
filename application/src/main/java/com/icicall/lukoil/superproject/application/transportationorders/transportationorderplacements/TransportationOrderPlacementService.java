package com.icicall.lukoil.superproject.application.transportationorders.transportationorderplacements;

import com.icicall.lukoil.superproject.application.tankerloads.TankerloadService;
import com.icicall.lukoil.superproject.application.transportationorders.TransportationOrderService;
import com.icicall.lukoil.superproject.common.customcargodeclarations.CustomCargoDeclarationDto;
import com.icicall.lukoil.superproject.common.web.amounts.AmountDto;
import com.icicall.lukoil.superproject.common.web.counterparties.Role;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.tankerloads.TankerloadDto;
import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchType.AGENT_OIL;
import static com.icicall.lukoil.superproject.common.web.utils.ObjectUtils.extractField;
import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;

@Service
@Transactional
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransportationOrderPlacementService {
    TransportationOrderService transportationOrderService;
    TankerloadService tankerloadService;

    public List<TransportationOrderDto> placeOrders(List<PlanBatchDto> planBatches,
                                                    TransportationOrderPlacementConfig placementConfig) {
        List<TransportationOrderDto> placedOrders = buildTransportationOrders(planBatches, placementConfig);

        transportationOrderService.save(placedOrders, placementConfig);

        return placedOrders;
    }

    private List<TransportationOrderDto> buildTransportationOrders(List<PlanBatchDto> planBatches,
                                                                  TransportationOrderPlacementConfig placementConfig) {
        return planBatches
                .stream()
                .sorted(comparing(PlanBatchDto::getCreatedTimestamp, nullsLast(naturalOrder())))
                .peek(pb -> pb.setExecutive(placementConfig.getUserPresentation().getLastNameWithInitials()))
                .map(pb -> buildTransportationOrder(pb, placementConfig))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public TransportationOrderDto placeOrderWithLastVersion(@NonNull PlanBatchDto planBatch,
                                                            TransportationOrderDto lastVersion,
                                                            TransportationOrderPlacementConfig placementConfig) {
        var updateLastVersion = buildTransportationOrderToUpdateLastVersion(planBatch, lastVersion, placementConfig);

        transportationOrderService.save(updateLastVersion);

        return updateLastVersion;
    }

    private TransportationOrderDto buildTransportationOrderToUpdateLastVersion(
            PlanBatchDto planBatch,
            TransportationOrderDto lastVersion,
            TransportationOrderPlacementConfig placementConfig) {
        planBatch.setExecutive(placementConfig.getUserPresentation().getLastNameWithInitials());

        var updatedTransportationOrderWithLastVersion = buildTransportationOrder(planBatch, placementConfig);

        updatedTransportationOrderWithLastVersion.setId(lastVersion.getId());
        updatedTransportationOrderWithLastVersion.setChangeNumber(lastVersion.getChangeNumber());
        updatedTransportationOrderWithLastVersion
                .setConfirmationChangeNumber(lastVersion.getConfirmationChangeNumber());

        return updatedTransportationOrderWithLastVersion;
    }

    private TransportationOrderDto buildTransportationOrder(PlanBatchDto planBatch,
                                                            TransportationOrderPlacementConfig placementConfig) {
        TransportationOrderDto linkedTransportationOrder =
                transportationOrderService.findLastLinkedTransportationOrder(planBatch.getId())
                        .orElse(null);

        TankerloadDto tankerload = tankerloadService.getTankerloadFromInitialPosition(planBatch.getId());

        LocalUserPresentation userPresentation = placementConfig.getUserPresentation();

        String transportationOrderSignatoryName = getSignatoryName(
                planBatch, PlanBatchDto::getTransportationOrderAuthorityDocument, ResponsiblePersonDto::getName);
        String transportationOrderSignatoryMiddleName = getSignatoryName(
                planBatch, PlanBatchDto::getTransportationOrderAuthorityDocument, ResponsiblePersonDto::getMiddleName);
        String transportationOrderSignatoryLastName = getSignatoryName(
                planBatch, PlanBatchDto::getTransportationOrderAuthorityDocument, ResponsiblePersonDto::getLastName);

        String refineryConfirmationSignatoryName = getSignatoryName(
                planBatch, PlanBatchDto::getRefineryConfirmationAuthorityDocument, ResponsiblePersonDto::getName);
        String refineryConfirmationSignatoryMiddleName = getSignatoryName(
                planBatch, PlanBatchDto::getRefineryConfirmationAuthorityDocument, ResponsiblePersonDto::getMiddleName);
        String refineryConfirmationSignatoryLastName = getSignatoryName(
                planBatch, PlanBatchDto::getRefineryConfirmationAuthorityDocument, ResponsiblePersonDto::getLastName);

        TransportationOrderDto.TransportationOrderDtoBuilder builder = TransportationOrderDto.builder()
                .id(UUID.randomUUID())
                .consignor(planBatch.getConsignor())
                .transportationContract(planBatch.getTransportationContract())
                .material(planBatch.getMaterial())
                .quantity(planBatch.getAmount().getValue())
                .headLossCalculated(planBatch.isHeadLossCalculated())
                .producer(planBatch.getProducer())
                .departurePoint(planBatch.getDeparturePoint())
                .destinationPoint(planBatch.getDestinationPoint())
                .salesPlace(planBatch.getSalesPlace())
                .destinationCountry(planBatch.getDestinationCountry())
                .consignee(planBatch.getConsignee())
                .subConsignee(planBatch.getSubConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .executive(userPresentation.getFullName())
                .executivePhoneNumber(userPresentation.getPhoneNumber())
                .ccd(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        CustomCargoDeclarationDto::getExternalNumber))
                .ccdRecipient(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        ccd -> ccd.getRecipient().getName()))
                .portPositionNumber(extractField(tankerload, TankerloadDto::getLoadingOrderPosition))
                .shippingDateSince(extractField(tankerload, TankerloadDto::getShippingDateSince))
                .shippingDateTill(extractField(tankerload, TankerloadDto::getShippingDateTill))
                .shippingPeriod(planBatch.getShippingPeriod())
                .creationDate(LocalDate.now())
                .transportationOrderType(placementConfig.getOrderType())
                .notes(planBatch.getNote())
                .compoundType(planBatch.getCompoundType())
                .scheduleOwnerName(planBatch.getScheduleOwnerName())
                .monthlyRequestNumber(planBatch.getMonthlyRequestNumber())
                .transportationOrderSignatoryName(transportationOrderSignatoryName)
                .transportationOrderSignatoryMiddleName(transportationOrderSignatoryMiddleName)
                .transportationOrderSignatoryLastName(transportationOrderSignatoryLastName)
                .transportationOrderAuthorityDocumentNumber(extractField(
                        planBatch.getTransportationOrderAuthorityDocument(), AuthorityDocumentDto::getNumber))
                .transportationOrderAuthorityDocumentDate(extractField(
                        planBatch.getTransportationOrderAuthorityDocument(), AuthorityDocumentDto::getSinceDate))
                .refineryConfirmationSignatoryName(refineryConfirmationSignatoryName)
                .refineryConfirmationSignatoryMiddleName(refineryConfirmationSignatoryMiddleName)
                .refineryConfirmationSignatoryLastName(refineryConfirmationSignatoryLastName)
                .refineryConfirmationAuthorityDocumentNumber(extractField(
                        planBatch.getRefineryConfirmationAuthorityDocument(), AuthorityDocumentDto::getNumber))
                .refineryConfirmationAuthorityDocumentDate(extractField(
                        planBatch.getRefineryConfirmationAuthorityDocument(), AuthorityDocumentDto::getSinceDate))
                .planBatch(planBatch);

        if (linkedTransportationOrder != null) {
            builder.changeNumber(linkedTransportationOrder.getChangeNumber() + 1)
                    .serialNumber(linkedTransportationOrder.getSerialNumber())
                    .number(linkedTransportationOrder.getNumber())
                    .outgoingNumber(linkedTransportationOrder.getOutgoingNumber())
                    .outgoingNumberDate(LocalDate.now())
                    .previousTransportationOrder(linkedTransportationOrder)
                    .confirmationChangeNumber(linkedTransportationOrder.getConfirmationChangeNumber());
        }

        var newTransportationOrder = builder.build();

        if (isRefineryConfirmationCanBeFormed(planBatch, newTransportationOrder)) {
            if (linkedTransportationOrder != null
                    && linkedTransportationOrder.getConfirmationChangeNumber() != null) {
                newTransportationOrder
                        .setConfirmationChangeNumber(buildConfirmationChangeNumber(planBatch,
                                linkedTransportationOrder));
            } else {
                newTransportationOrder.setConfirmationChangeNumber(0);
            }
        }

        planBatch.setTransportationOrder(newTransportationOrder);

        return newTransportationOrder;
    }

    public boolean isRefineryConfirmationCanBeFormed(PlanBatchDto planBatch,
                                                     TransportationOrderDto createdTransportationOrder) {
        return planBatch != null
                && planBatch.getPlanBatchType() == AGENT_OIL
                && createdTransportationOrder != null
                && createdTransportationOrder.getSubConsignee() != null
                && createdTransportationOrder.getSubConsignee().hasRole(Role.NPZ);
    }

    private int buildConfirmationChangeNumber(PlanBatchDto planBatch,
                                              TransportationOrderDto linkedTransportationOrder) {
        return isFieldsForRefineryConfirmationChanged(planBatch, linkedTransportationOrder)
                ? linkedTransportationOrder.getConfirmationChangeNumber() + 1
                : linkedTransportationOrder.getConfirmationChangeNumber();
    }

    public boolean isFieldsForRefineryConfirmationChanged(PlanBatchDto planBatch,
                                                          TransportationOrderDto lastTransportationOrder) {
        return planBatch.getAmount().getValue().compareTo(lastTransportationOrder.getQuantity()) != 0
                || !Objects.equals(planBatch.getSubConsignee(), lastTransportationOrder.getSubConsignee())
                || !Objects.equals(planBatch.getShippingPeriod(), lastTransportationOrder.getShippingPeriod())
                || !Objects.equals(planBatch.getProducer(), lastTransportationOrder.getProducer())
                || !Objects.equals(planBatch.getConsignee(), lastTransportationOrder.getConsignee());
    }

    public TransportationOrderDto buildPreviewTransportationOrder(PlanBatchDto planBatch,
                                                                  TransportationOrderDto lastOrder) {
        if (planBatch.getId() == null) {
            return null;
        }

        return lastOrder == null
                ? buildPreviewTransportationOrder(planBatch, PrototypeTransportationOrderPropertyHolder.getEmpty())
                : buildPreviewTransportationOrder(planBatch, PrototypeTransportationOrderPropertyHolder.of(
                        lastOrder.getNumber(), lastOrder.getChangeNumber() + 1));
    }

    private TransportationOrderDto buildPreviewTransportationOrder(
            PlanBatchDto planBatch,
            PrototypeTransportationOrderPropertyHolder properties) {
        TransportationOrderPlacementConfig placementConfig = properties.getPlacementConfig();
        LocalUserPresentation userPresentation =
                extractField(placementConfig, TransportationOrderPlacementConfig::getUserPresentation);
        TankerloadDto tankerload = tankerloadService.getTankerloadFromInitialPosition(planBatch.getId());

        String executive = extractField(userPresentation, LocalUserPresentation::getFullName);
        String executivePhoneNumber = extractField(userPresentation, LocalUserPresentation::getPhoneNumber);

        String transportationOrderSignatoryName = getSignatoryName(
                planBatch, PlanBatchDto::getTransportationOrderAuthorityDocument, ResponsiblePersonDto::getName);
        String transportationOrderSignatoryMiddleName = getSignatoryName(
                planBatch, PlanBatchDto::getTransportationOrderAuthorityDocument, ResponsiblePersonDto::getMiddleName);
        String transportationOrderSignatoryLastName = getSignatoryName(
                planBatch, PlanBatchDto::getTransportationOrderAuthorityDocument, ResponsiblePersonDto::getLastName);

        String refineryConfirmationSignatoryName = getSignatoryName(
                planBatch, PlanBatchDto::getRefineryConfirmationAuthorityDocument, ResponsiblePersonDto::getName);
        String refineryConfirmationSignatoryMiddleName = getSignatoryName(
                planBatch, PlanBatchDto::getRefineryConfirmationAuthorityDocument, ResponsiblePersonDto::getMiddleName);
        String refineryConfirmationSignatoryLastName = getSignatoryName(
                planBatch, PlanBatchDto::getRefineryConfirmationAuthorityDocument, ResponsiblePersonDto::getLastName);

        var builder = TransportationOrderDto.builder()
                .monthlyRequestNumber(planBatch.getMonthlyRequestNumber())
                .number(properties.getNumber())
                .consignor(planBatch.getConsignor())
                .transportationContract(planBatch.getTransportationContract())
                .material(planBatch.getMaterial())
                .quantity(extractField(planBatch.getAmount(), AmountDto::getValue))
                .headLossCalculated(planBatch.isHeadLossCalculated())
                .producer(planBatch.getProducer())
                .departurePoint(planBatch.getDeparturePoint())
                .destinationPoint(planBatch.getDestinationPoint())
                .salesPlace(planBatch.getSalesPlace())
                .destinationCountry(planBatch.getDestinationCountry())
                .consignee(planBatch.getConsignee())
                .subConsignee(planBatch.getSubConsignee())
                .tariffPayer(planBatch.getTransportationTariffPayer())
                .market(planBatch.getMarket())
                .exporter(planBatch.getExporter())
                .executive(executive)
                .executivePhoneNumber(executivePhoneNumber)
                .ccd(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        CustomCargoDeclarationDto::getExternalNumber))
                .ccdRecipient(extractField(planBatch.getTemporaryCustomCargoDeclaration(),
                        ccd -> ccd.getRecipient().getName()))
                .portPositionNumber(extractField(tankerload, TankerloadDto::getLoadingOrderPosition))
                .shippingDateSince(extractField(tankerload, TankerloadDto::getShippingDateSince))
                .shippingDateTill(extractField(tankerload, TankerloadDto::getShippingDateTill))
                .shippingPeriod(planBatch.getShippingPeriod())
                .notes(planBatch.getNote())
                .compoundType(planBatch.getCompoundType())
                .transportationOrderType(extractField(
                        placementConfig, TransportationOrderPlacementConfig::getOrderType))
                .scheduleOwnerName(planBatch.getScheduleOwnerName())
                .transportationOrderSignatoryName(transportationOrderSignatoryName)
                .transportationOrderSignatoryMiddleName(transportationOrderSignatoryMiddleName)
                .transportationOrderSignatoryLastName(transportationOrderSignatoryLastName)
                .transportationOrderAuthorityDocumentNumber(extractField(
                        planBatch.getTransportationOrderAuthorityDocument(), AuthorityDocumentDto::getNumber))
                .transportationOrderAuthorityDocumentDate(extractField(
                        planBatch.getTransportationOrderAuthorityDocument(), AuthorityDocumentDto::getSinceDate))
                .refineryConfirmationSignatoryName(refineryConfirmationSignatoryName)
                .refineryConfirmationSignatoryMiddleName(refineryConfirmationSignatoryMiddleName)
                .refineryConfirmationSignatoryLastName(refineryConfirmationSignatoryLastName)
                .refineryConfirmationAuthorityDocumentNumber(extractField(
                        planBatch.getRefineryConfirmationAuthorityDocument(), AuthorityDocumentDto::getNumber))
                .refineryConfirmationAuthorityDocumentDate(extractField(
                        planBatch.getRefineryConfirmationAuthorityDocument(), AuthorityDocumentDto::getSinceDate))
                .planBatch(planBatch);

        Integer changeNumber = properties.getChangeNumber();
        if (changeNumber != null) {
            builder.changeNumber(changeNumber);
        }

        return builder.build();
    }

    private String getSignatoryName(PlanBatchDto planBatch,
                                    Function<PlanBatchDto, AuthorityDocumentDto> getAuthorityDocumentFunction,
                                    Function<ResponsiblePersonDto, String> getNameFunction) {
        val authority = extractField(
                getAuthorityDocumentFunction.apply(planBatch), AuthorityDocumentDto::getAuthority);

        return authority != null
                ? extractField(authority.getResponsiblePerson(), getNameFunction, "")
                : "";
    }

    public TransportationOrderDto buildDraftTransportationOrder(PlanBatchDto planBatch,
                                                                TransportationOrderPlacementConfig placementConfig) {
        return buildDraftTransportationOrder(planBatch, null, placementConfig);
    }

    public TransportationOrderDto buildDraftTransportationOrder(PlanBatchDto planBatch,
                                                                TransportationOrderDto lastOrder,
                                                                TransportationOrderPlacementConfig placementConfig) {
        String draftNumberName = placementConfig.getTransportationOrderPlacementBundle().getString("draft");

        Integer changeNumber = placementConfig.isMultipleCorrection()
                ? extractField(lastOrder, order -> order.getChangeNumber() + 1)
                : extractField(lastOrder, TransportationOrderDto::getChangeNumber);

        TransportationOrderDto builtOrder =
                buildPreviewTransportationOrder(planBatch, PrototypeTransportationOrderPropertyHolder.of(
                draftNumberName, changeNumber, placementConfig));

        builtOrder.setPreviousTransportationOrder(lastOrder);

        return builtOrder;
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private static class PrototypeTransportationOrderPropertyHolder {
        String number;
        Integer changeNumber;
        TransportationOrderPlacementConfig placementConfig;

        private PrototypeTransportationOrderPropertyHolder() {

        }

        private PrototypeTransportationOrderPropertyHolder(String number,
                                                           Integer changeNumber) {
            this(number, changeNumber, null);
        }

        private PrototypeTransportationOrderPropertyHolder(String number,
                                                           Integer changeNumber,
                                                           TransportationOrderPlacementConfig placementConfig) {
            this.number = number;
            this.changeNumber = changeNumber;
            this.placementConfig = placementConfig;
        }

        private static PrototypeTransportationOrderPropertyHolder getEmpty() {
            return new PrototypeTransportationOrderPropertyHolder();
        }

        private static PrototypeTransportationOrderPropertyHolder of(String number, Integer changeNumber) {
            return new PrototypeTransportationOrderPropertyHolder(number, changeNumber);
        }

        private static PrototypeTransportationOrderPropertyHolder of(
                String number,
                Integer changeNumber,
                TransportationOrderPlacementConfig placementConfig) {
            return new PrototypeTransportationOrderPropertyHolder(number, changeNumber, placementConfig);
        }
    }
}
