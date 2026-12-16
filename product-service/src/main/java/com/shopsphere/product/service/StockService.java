package com.shopsphere.product.service;

import com.shopsphere.product.entity.ReservationStatus;
import com.shopsphere.product.entity.StockReservation;
import com.shopsphere.product.event.OrderCancelledEvent;
import com.shopsphere.product.event.OrderCreatedEvent;
import com.shopsphere.product.event.StockResultEvent;
import com.shopsphere.product.repository.ProductRepository;
import com.shopsphere.product.repository.StockReservationRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private final ProductRepository products;
    private final StockReservationRepository reservations;
    private final TransactionTemplate tx;
    private final CacheManager cacheManager;

    public StockService(ProductRepository products, StockReservationRepository reservations,
                        TransactionTemplate tx, CacheManager cacheManager) {
        this.products = products;
        this.reservations = reservations;
        this.tx = tx;
        this.cacheManager = cacheManager;
    }

    public StockResultEvent reserve(OrderCreatedEvent event) {
        Optional<StockReservation> existing = reservations.findById(event.orderId());
        if (existing.isPresent()) {
            return toResult(event.orderId(), existing.get().getStatus());
        }

        List<OrderCreatedEvent.Item> items = event.items().stream()
                .sorted(Comparator.comparing(OrderCreatedEvent.Item::productId))
                .toList();

        Boolean reserved = tx.execute(status -> {
            for (OrderCreatedEvent.Item item : items) {
                if (products.decreaseStock(item.productId(), item.quantity()) == 0) {
                    status.setRollbackOnly();
                    return false;
                }
            }
            reservations.save(new StockReservation(event.orderId(), ReservationStatus.RESERVED));
            return true;
        });

        if (!Boolean.TRUE.equals(reserved)) {
            reservations.save(new StockReservation(event.orderId(), ReservationStatus.REJECTED));
            return toResult(event.orderId(), ReservationStatus.REJECTED);
        }
        evictFromCache(items.stream().map(OrderCreatedEvent.Item::productId).toList());
        return toResult(event.orderId(), ReservationStatus.RESERVED);
    }

    private void evictFromCache(List<Long> productIds) {
        Cache cache = cacheManager.getCache(ProductService.CACHE);
        if (cache != null) {
            productIds.forEach(cache::evict);
        }
    }

    private StockResultEvent toResult(Long orderId, ReservationStatus status) {
        boolean ok = status != ReservationStatus.REJECTED;
        return new StockResultEvent(orderId, ok, ok ? null : "Insufficient stock");
    }

    public void release(OrderCancelledEvent event) {
        tx.executeWithoutResult(status -> {
            Optional<StockReservation> reservation = reservations.findById(event.orderId());
            if (reservation.isPresent() && reservation.get().getStatus() == ReservationStatus.RESERVED) {
                event.items().forEach(i -> products.increaseStock(i.productId(), i.quantity()));
                reservation.get().setStatus(ReservationStatus.RELEASED);
            }
        });
        evictFromCache(event.items().stream().map(OrderCreatedEvent.Item::productId).toList());
    }
}
