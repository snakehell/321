package com.icicall.lukoil.superproject.web.transportationorders;

import com.icicall.lukoil.superproject.common.web.transportationorders.TransportationOrderDto;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransportationOrderDocumentSaverHolder {
    @Setter
    UUID documentHeaderId;
    final String username;
    final String fileName;
    final String contentType;
    final List<TransportationOrderDto> placedOrders;
    final byte[] excelContent;

    public TransportationOrderDocumentSaverHolder(String fileName,
                                                  String username,
                                                  List<TransportationOrderDto> placedOrders,
                                                  byte[] excelContent) {
        this.fileName = fileName;
        this.username = username;
        this.contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        this.placedOrders = new ArrayList<>(placedOrders);
        this.excelContent = excelContent;
    }
}
