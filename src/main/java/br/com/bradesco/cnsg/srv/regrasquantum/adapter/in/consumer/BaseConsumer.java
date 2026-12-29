package br.com.bradesco.cnsg.srv.regrasquantum.adapter.in.consumer;

import com.azure.messaging.servicebus.ServiceBusErrorContext;
import com.azure.messaging.servicebus.ServiceBusReceivedMessageContext;

public interface BaseConsumer {

    void onMessage(ServiceBusReceivedMessageContext context);

    void onError(ServiceBusErrorContext context);

}
