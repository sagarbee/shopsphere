package com.shopsphere.order.service;

import com.shopsphere.order.client.ProductClient;
import com.shopsphere.order.dto.*;
import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderItem;
import com.shopsphere.order.entity.OrderStatus;
import com.shopsphere.order.event.OrderCancelledEvent;
import com.shopsphere.order.event.OrderCreatedEvent;
import com.shopsphere.order.event.StockResultEvent;
import com.shopsphere.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private static final Logger LOG = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orders;
    private final ProductClient productClient;
    private final ApplicationEventPublisher event;
    private final TransactionOperations tx;

    public OrderService(OrderRepository orders, ProductClient productClient, ApplicationEventPublisher event, TransactionOperations tx) {
        this.orders = orders;
        this.productClient = productClient;
        this.event = event;
        this.tx = tx;
    }

    public OrderResponse placeOrder(String userEmail, CreateOrderRequest request) {

        Map<Long, Integer> wanted = new LinkedHashMap<>();
        request.items().forEach(i -> wanted.merge(i.productId(), i.quantity(), Integer::sum));

        Order order = new Order(userEmail);
        wanted.forEach((productId, quantity) -> {
            ProductDto product = productClient.getProduct(productId);          // sync call: we need the price now
            if (product.stockQuantity() < quantity) {                          // fast feedback for the customer
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for product " + product.id() + " (" + product.name() + ")");
            }
            order.addItem(new OrderItem(product.id(), product.name(), product.price(), quantity));
        });

        //Order saved = orders.save(order);

        Order saved = tx.execute(status -> {
            Order o = orders.save(order);
            event.publishEvent(new OrderCreatedEvent(o.getId(),o.getUserEmail(),toEventItems(o)));
            return o;
        });

        return OrderResponse.from(saved);
    }

    private List<OrderCreatedEvent.Item> toEventItems(Order order) {
        return order.getItems().stream()
                .map(i -> new OrderCreatedEvent.Item(i.getProductId(), i.getQuantity()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummary> myOrders(String userEmail, Pageable pageable) {
        return PageResponse.from(orders.findByUserEmail(userEmail, pageable).map(OrderSummary::from));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id, String userEmail, boolean admin) {
        return OrderResponse.from(findVisible(id, userEmail, admin));
    }

    @Transactional
    public void handleStockResult(StockResultEvent event) {
        Order order = orders.findById(event.orderId()).orElse(null);
        if (order == null) {
            LOG.warn("Stock result for unknown order {}", event.orderId());
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING) {      // duplicate / late message -> ignore (idempotent)
            return;
        }
        if (event.reserved()) {
            order.confirm();
        } else {
            order.reject(event.reason());
        }
        LOG.info("Order {} is now {}", order.getId(), order.getStatus());
    }

    private Order findVisible(Long id, String userEmail, boolean admin) {
        Order order = orders.findWithItemsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
        if (!admin && !order.getUserEmail().equalsIgnoreCase(userEmail)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id);
        }
        return order;
    }

    @Transactional
    public OrderResponse cancel(Long id, String userEmail, boolean admin) {
        Order order = findVisible(id, userEmail, admin);
        if (order.getStatus() == OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is still being processed, try again in a moment");
        }
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order cannot be cancelled in status " + order.getStatus());
        }
        order.cancel();
        event.publishEvent(new OrderCancelledEvent(order.getId(), toEventItems(order)));
        return OrderResponse.from(order);
    }
}
