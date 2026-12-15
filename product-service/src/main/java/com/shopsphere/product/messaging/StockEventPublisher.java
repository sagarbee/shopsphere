package com.shopsphere.product.messaging;

import com.shopsphere.product.event.EventJson;
import com.shopsphere.product.event.StockResultEvent;
import com.shopsphere.product.event.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class StockEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(StockEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;

    public StockEventPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    public void publish(StockResultEvent event) {

        kafka.send(Topics.STOCK_RESULT, String.valueOf(event.orderId()), EventJson.toJson(event))
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish stock result for order {}", event.orderId(), ex);
                    } else {
                        log.info("Published stock result for order {}: reserved={}", event.orderId(), event.reserved());
                    }
                });
    }
}
