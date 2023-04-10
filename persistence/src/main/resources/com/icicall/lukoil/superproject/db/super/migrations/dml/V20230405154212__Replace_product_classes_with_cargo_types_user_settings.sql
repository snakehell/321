update user_restriction_elements set type = 'CARGO_TYPE', value = 'OIL_PRODUCT'
    where type = 'PRODUCT_CLASS' and value = '602010000000000';

update user_restriction_elements set type = 'CARGO_TYPE', value = 'OIL'
    where type = 'PRODUCT_CLASS' and value = '602050200000000';

update user_restriction_elements set type = 'CARGO_TYPE', value = 'GAS_CONDENSATE'
    where type = 'PRODUCT_CLASS' and value = '602050100000000';

delete from user_restriction_elements where type = 'PRODUCT_CLASS';
