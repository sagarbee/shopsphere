package com.shopsphere.order.messaging;

import com.shopsphere.order.event.EventJson;
import com.shopsphere.order.event.StockResultEvent;
import com.shopsphere.order.event.Topics;
import com.shopsphere.order.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockResultListener {

    private final OrderService orderService;

    public StockResultListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = Topics.STOCK_RESULT)
    public void onStockResult(String payload) {
        orderService.handleStockResult(EventJson.fromJson(payload, StockResultEvent.class));
    }
}
