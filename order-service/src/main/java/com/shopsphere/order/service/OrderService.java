package com.shopsphere.order.service;

import com.shopsphere.order.client.ProductClient;
import com.shopsphere.order.dto.*;
import com.shopsphere.order.entity.Order;
import com.shopsphere.order.entity.OrderItem;
import com.shopsphere.order.repository.OrderRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final ProductClient productClient;

    public OrderService(OrderRepository orders, ProductClient productClient) {
        this.orders = orders;
        this.productClient = productClient;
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

        Order saved = orders.save(order);
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummary> myOrders(String userEmail, Pageable pageable) {
        return PageResponse.from(orders.findByUserEmail(userEmail, pageable).map(OrderSummary::from));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id, String userEmail, boolean admin) {
        return OrderResponse.from(findVisible(id, userEmail, admin));
    }

    private Order findVisible(Long id, String userEmail, boolean admin) {
        Order order = orders.findWithItemsById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
        if (!admin && !order.getUserEmail().equalsIgnoreCase(userEmail)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id);
        }
        return order;
    }
}
