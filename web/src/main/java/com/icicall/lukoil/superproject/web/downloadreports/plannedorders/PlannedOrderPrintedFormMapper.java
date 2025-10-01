package com.icicall.lukoil.superproject.web.downloadreports.plannedorders;

import com.icicall.lukoil.superproject.common.web.plannedorders.PlannedOrderDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.ResponsiblePersonDto;
import com.icicall.lukoil.superproject.common.web.responsiblepersons.authorities.AuthorityDocumentDto;
import com.icicall.lukoil.superproject.common.web.utils.FullNameFormatUtils;
import com.icicall.lukoil.superproject.common.web.utils.StringUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.mapstruct.Named;

import java.util.Collection;
import java.util.stream.Collectors;

import static com.icicall.lukoil.superproject.web.utils.Constants.COMMA;
import static com.icicall.lukoil.superproject.web.utils.Constants.SEMICOLON;

public abstract class PlannedOrderPrintedFormMapper {

    @Named(MethodNames.EXTRACT_SIGNATORY)
    protected String extractSignatory(AuthorityDocumentDto authorityDocument) {
        ResponsiblePersonDto signatory = authorityDocument.getAuthority().getResponsiblePerson();
        return FullNameFormatUtils.formatStartingWithInitials(
                signatory.getName(),
                signatory.getMiddleName(),
                signatory.getLastName()).toUpperCase();
    }

    @Named(MethodNames.EXTRACT_EXECUTORS)
    protected String extractExecutors(Collection<ResponsiblePersonDto> executors) {
        return executors.stream()
                .map(e -> {
                    String fullName = e.getFullName().toUpperCase();
                    String phone = e.getPhone();
                    return StringUtils.isBlank(phone)
                            ? fullName
                            : fullName + COMMA + phone;
                })
                .collect(Collectors.joining(SEMICOLON));
    }

    @Named(MethodNames.BUILD_TRANSPORTATION_CONTRACT)
    protected PlannedOrderTransportationContract buildTransportationContract(PlannedOrderDto plannedOrder) {
        return PlannedOrderTransportationContract.builder()
                .registryNumber(plannedOrder.getTransportationContract().getRegistryNumber())
                .fullNumber(plannedOrder.getTransportationContract().getFullNumber())
                .additionalAgreementNumber(plannedOrder.getTransportationContract().getAdditionalAgreementNumber())
                .creationDate(plannedOrder.getTransportationContract().getCreationDate())
                .build();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    static final class MethodNames {
        static final String EXTRACT_SIGNATORY = "extractSignatory";
        static final String EXTRACT_EXECUTORS = "extractExecutors";
        static final String BUILD_TRANSPORTATION_CONTRACT = "buildTransportationContract";
    }
}
