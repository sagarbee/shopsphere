package com.shopsphere.product.messaging;

import com.shopsphere.product.event.*;
import com.shopsphere.product.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventsListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventsListener.class);

    private final StockService stockService;
    private final StockEventPublisher publisher;

    public OrderEventsListener(StockService stockService, StockEventPublisher publisher) {
        this.stockService = stockService;
        this.publisher = publisher;
    }

    @KafkaListener(topics = Topics.ORDER_CREATED)
    public void onOrderCreated(String payload) {
        OrderCreatedEvent event = EventJson.fromJson(payload, OrderCreatedEvent.class);
        log.info("Received order-created for order {}", event.orderId());
        StockResultEvent result = stockService.reserve(event);
        publisher.publish(result);
    }

    @KafkaListener(topics = Topics.ORDER_CANCELLED)
    public void onOrderCancelled(String payload) {
        OrderCancelledEvent event = EventJson.fromJson(payload, OrderCancelledEvent.class);
        log.info("Received order-cancelled for order {}", event.orderId());
        stockService.release(event);
    }
}
