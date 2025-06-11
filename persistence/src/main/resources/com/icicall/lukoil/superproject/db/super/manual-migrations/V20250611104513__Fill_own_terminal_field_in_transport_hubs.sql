update transport_hubs
    set own_terminal = 'false'
    where id not in ('823cb0ae-d52a-4bbd-a054-fa2f94a49b0d', 'a7bf4f84-6163-40fe-a5f1-9529e3f2d8fb', '10649d03-4f95-4c52-8820-83ac30cc7a39');
