package com.icicall.lukoil.superproject.domain.main.messages;

import java.time.Instant;
import java.util.UUID;

public abstract class Message {
    public abstract UUID getMessageGuid();

    public abstract Instant getMessageTimestamp();

    public abstract String getSystemSender();

    public abstract String getSystemReceiver();
}
