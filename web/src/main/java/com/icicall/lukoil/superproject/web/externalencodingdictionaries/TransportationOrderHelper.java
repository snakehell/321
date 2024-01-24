package com.icicall.lukoil.superproject.web.externalencodingdictionaries;

import com.icicall.ideal.idealfaces.util.Toasts;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryBelonging;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDocumentType;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionaryDto;
import com.icicall.lukoil.superproject.common.web.externalencodingdictionaries.ExternalEncodingDictionarySearchCriteria;
import com.icicall.lukoil.superproject.common.web.planbatches.PlanBatchDto;
import com.icicall.lukoil.superproject.common.web.routenodes.RouteNodeDto;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import javax.faces.view.ViewScoped;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;

import static java.text.MessageFormat.format;

@Component
@ViewScoped
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderHelper {
    final ResourceBundle messagesBundle;

    private Set<String> getRouteNodesCodes(List<PlanBatchDto> planBatches) {
        Set<String> dictionaryCodes = new HashSet<>();

        for (PlanBatchDto planBatch : planBatches) {
            if (planBatch.getDestinationPoint() != null && planBatch.getDestinationPoint().getCode() != null) {
                dictionaryCodes.add(planBatch.getDestinationPoint().getCode());
            }

            if (planBatch.getDeparturePoint() != null && planBatch.getDeparturePoint().getCode() != null) {
                dictionaryCodes.add(planBatch.getDeparturePoint().getCode());
            }
        }

        return dictionaryCodes;
    }

    public ExternalEncodingDictionarySearchCriteria getRouteNodeSearchCriteria(List<PlanBatchDto> planBatches) {
        Set<String> routeNodeCodes = getRouteNodesCodes(planBatches);

        if (routeNodeCodes.isEmpty()) {
            return null;
        }

        return ExternalEncodingDictionarySearchCriteria.builder()
                .dictionaryCodes(routeNodeCodes)
                .belonging(ExternalEncodingDictionaryBelonging.TN)
                .documentType(ExternalEncodingDictionaryDocumentType.ROUTE_NODE)
                .build();
    }

    public void displayMatchesWarningMessages(
            Map<ExternalEncodingDictionaryDocumentType, Map<String, List<ExternalEncodingDictionaryDto>>> matches,
            List<PlanBatchDto> planBatches) {
        if (matches.containsKey(ExternalEncodingDictionaryDocumentType.ROUTE_NODE)) {
            displayDestinationPointsWarningMessages(
                    matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE), planBatches);

            displayDeparturePointsWarningMessages(
                    matches.get(ExternalEncodingDictionaryDocumentType.ROUTE_NODE), planBatches);
        }
    }

    private void displayDeparturePointsWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                                       List<PlanBatchDto> planBatches) {
        WarningMessage message = getWarningMessageData(PlanBatchDto::getDeparturePoint, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank()) {
            Toasts.showInfo(format(
                    messagesBundle.getString("departurePointsDescriptionsNotFound"),
                    message.getNoMatchesFound()), Duration.ofSeconds(10));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            Toasts.showInfo(format(messagesBundle.getString("departurePointsTooManyDescriptions"),
                    message.getTooManyMatchesFound()), Duration.ofSeconds(10));
        }
    }

    private void displayDestinationPointsWarningMessages(Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                                         List<PlanBatchDto> planBatches) {
        WarningMessage message = getWarningMessageData(PlanBatchDto::getDestinationPoint, matches, planBatches);

        if (!message.getNoMatchesFound().isBlank()) {
            Toasts.showInfo(format(
                    messagesBundle.getString("destinationPointsDescriptionsNotFound"),
                    message.getNoMatchesFound()), Duration.ofSeconds(10));
        }

        if (!message.getTooManyMatchesFound().isBlank()) {
            Toasts.showInfo(format(messagesBundle.getString("destinationPointsTooManyDescriptions"),
                    message.getTooManyMatchesFound()), Duration.ofSeconds(10));
        }
    }

    private WarningMessage getWarningMessageData(Function<PlanBatchDto, RouteNodeDto> mapFunction,
                                                 Map<String, List<ExternalEncodingDictionaryDto>> matches,
                                                 List<PlanBatchDto> planBatches) {
        StringJoiner noMatchesFound = new StringJoiner(", ");
        StringJoiner tooManyMatchesFound = new StringJoiner(", ");

        for (PlanBatchDto p : planBatches) {
            RouteNodeDto routeNode = mapFunction.apply(p);
            if (routeNode == null || routeNode.getCode() == null) {
                continue;
            }

            if (matches.containsKey(routeNode.getCode())) {
                List<ExternalEncodingDictionaryDto> desc = matches.get(routeNode.getCode());
                if (desc.size() > 1) {
                    tooManyMatchesFound.add(String.format("№ %s", p.getId()));
                }
            } else {
                noMatchesFound.add(String.format("№ %s", p.getId()));
            }
        }

        return new WarningMessage(noMatchesFound.toString(), tooManyMatchesFound.toString());
    }

    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private class WarningMessage {
        String noMatchesFound;
        String tooManyMatchesFound;
    }
}
