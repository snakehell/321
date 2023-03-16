alter table if exists tankers alter column deleted set default false,
                              alter column deleted set not null;
