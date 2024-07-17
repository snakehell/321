package com.icicall.lukoil.superproject.common.web.downloadreports.masstransferact;

import com.icicall.lukoil.superproject.common.web.counterparties.CounterpartyDto;
import com.icicall.lukoil.superproject.common.web.enums.TransneftParticipation;
import com.icicall.lukoil.superproject.common.web.userpresentation.LocalUserPresentation;
import lombok.Builder;
import lombok.Value;

import java.time.YearMonth;

@Value
@Builder
public class MassTransferActSearchCriteria {
    YearMonth month;
    CounterpartyDto producer;
    TransneftParticipation transneftParticipation;
    LocalUserPresentation localUserPresentation;
    String username;
}
