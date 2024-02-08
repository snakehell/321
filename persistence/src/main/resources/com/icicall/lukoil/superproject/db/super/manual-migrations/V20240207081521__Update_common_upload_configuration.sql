delete from upload_configuration_values
    using upload_configurations
where upload_configuration_values.upload_configuration_id = upload_configurations.id
  and upload_configurations.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG'
  and upload_configuration_values.key = 'loadingAmountTotal';
