create table if not exists contract_enforcement_report_settings (
   type              varchar not null,
   value             varchar not null,

   constraint contract_enforcement_report_settings_pk primary key (type)
);
