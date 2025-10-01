create index if not exists user_restriction_elements_search_idx
    on user_restriction_elements(cast(username as text), cast(type as text));
