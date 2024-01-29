update tankerloads tl
set flag = t.flag
from tankers t
where tl.tanker_id = t.id;
