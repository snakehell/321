update tankers as t set tanker_sub_type_id = st.id
from tanker_sub_types st
where st.sub_type_name = t.sub_type;
