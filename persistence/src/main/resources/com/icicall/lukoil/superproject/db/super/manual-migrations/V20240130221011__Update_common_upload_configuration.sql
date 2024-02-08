update upload_configuration_values as v set key = 'loadingActNumberData'
from upload_configurations c
where c.id = v.upload_configuration_id
    and c.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG'
    and v.key = 'loadingVehicleNumber';
