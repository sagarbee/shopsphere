package com.shopsphere.order.messaging;

import com.shopsphere.order.event.EventJson;
import com.shopsphere.order.event.OrderCancelledEvent;
import com.shopsphere.order.event.OrderCreatedEvent;
import com.shopsphere.order.event.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;


@Component
public class OrderEventPublisher {

    private static final Logger LOG = LoggerFactory.getLogger(OrderEventPublisher.class);
    private final KafkaTemplate<String,String> kafka;

    public OrderEventPublisher(KafkaTemplate<String,String> kafka){
        this.kafka = kafka;
    }

    @TransactionalEventListener
    public void onOrderCreated(OrderCreatedEvent event){
        send(Topics.ORDER_CREATED, event.orderId(), EventJson.toJson(event));
    }

    @TransactionalEventListener
    public void onOrderCancelled(OrderCancelledEvent event) {
        send(Topics.ORDER_CANCELLED, event.orderId(), EventJson.toJson(event));
    }

    private void send(String topic, Long orderId, String json){
        kafka.send(topic,String.valueOf(orderId),json).whenComplete(
                (result,ex)->{
                    if(ex != null){
                        LOG.error("Failed to publish to {} for order {}",topic,orderId,ex);
                    }else{
                        LOG.info("Published to {} for order {}",topic,orderId);
                    }
                }
        );
    }

}
