package com.deliverydispatch.providers.messaging;

public interface MessageProvider {

    MessageReceipt send(MessageRequest request);
}
