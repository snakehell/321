update upload_configurations set display_name = 'Коносамент с контейнерами' where name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG';
update upload_configurations set display_name = 'Коносамент без контейнеров' where name = 'BILL_OF_LADING_WITHOUT_CONTAINERS_UPLOADS_CONFIG';
update upload_configurations set display_name = 'Автодорожные накладные' where name = 'TRANSSHIPMENT_ACT_UPLOADS_AUTO_DISPATCH_COMMON_CONFIG';
update upload_configurations set display_name = 'РПК' where name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG';
update upload_configurations set display_name = 'Акты приема' where name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_RECEIPT_CONFIG';
update upload_configurations set display_name = 'Железнодорожные накладные' where name = 'TRANSSHIPMENT_ACT_UPLOADS_RAILWAY_DISPATCH_COMMON_CONFIG';
update upload_configurations set display_name = 'Акты приема росинспекторат' where name = 'TRANSSHIPMENT_ACT_UPLOADS_ROSINSPEKTORAT_RECEIPT_CONFIG';
