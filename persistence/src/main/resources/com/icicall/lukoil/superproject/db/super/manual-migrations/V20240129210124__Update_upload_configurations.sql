update upload_configurations set charset = 'Cp866';

update upload_configuration_values as v set required = false
from upload_configurations c
where c.id = v.upload_configuration_id
    and ((c.data_type = 'TN_ORDERS' and v.key in ('materialId', 'material'))
        or (c.data_type = 'TN_SERVICE_PAYMENTS' and v.key in ('documentTypeId', 'paymentAssignmentNumber', 'paymentAssignmentOrderNumber'))
        or (c.data_type = 'TN_PAYMENT_DOCUMENT' and v.key in ('paymentAssignmentCode', 'paymentAssignmentNumber', 'paymentAssignmentOrderNumber'))
        or (c.data_type = 'TRANSSHIPMENT_ACT_UPLOADS' and v.key in ('shipmentAmount', 'drainActNumber', 'drainAmount',
                                                                    'loadingVehicleNumber', 'loadingAmount', 'loadingAmountTotal',
                                                                    'loadingActDate', 'loadingInstruction', 'loadingInstructionDate',
                                                                    'customsCargoDeclaration', 'destinationPortCode', 'materialCode',
                                                                    'resourceOwnerCode'))
        or (c.data_type = 'MIGRATION_TRANSSHIPMENT_ACT_UPLOADS' and v.key in ('routeTelegram', 'waybillNumber', 'vehicleNumber',
                                                                             'shipmentAmount', 'shipmentDate', 'drainActNumber',
                                                                             'drainAmount', 'drainActDate', 'drainVehicleType',
                                                                             'loadingVehicleNumber', 'loadingVehicleType', 'loadingActNumber',
                                                                             'loadingAmount', 'loadingAmountTotal', 'loadingActDate',
                                                                             'lossesExist', 'loadingInstruction', 'loadingInstructionDate',
                                                                             'customsCargoDeclaration', 'inspectorReport', 'departurePortCode',
                                                                              'destinationPortCode', 'materialCode', 'resourceOwnerCode')));
