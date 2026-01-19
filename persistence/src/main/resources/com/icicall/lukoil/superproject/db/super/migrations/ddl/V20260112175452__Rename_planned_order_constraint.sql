alter table if exists planned_order_comments_aud
    rename constraint planned_order_comments_rev_fk to planned_order_comments_aud_rev_fk;
