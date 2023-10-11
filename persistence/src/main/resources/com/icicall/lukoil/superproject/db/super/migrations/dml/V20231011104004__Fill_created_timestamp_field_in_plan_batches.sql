update plan_batches pb
set created_timestamp = (select to_timestamp(cr.timestamp / 1000)
                         from plan_batches_aud pba
                                  join custom_revinfo cr on pba.rev = cr.id
                         where pba.id = pb.id and pba.revtype = 0)
