package com.example.recycle.service;

import com.example.recycle.model.CreateOrderRequest;
import com.example.recycle.model.EvaluationRequest;
import com.example.recycle.model.Phone;
import com.example.recycle.model.RecycleOrder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {
    private final Map<Long, RecycleOrder> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final EvaluationService evaluationService;

    public OrderService(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    public RecycleOrder createOrder(Phone phone, CreateOrderRequest request) {
        var evalRequest = new EvaluationRequest(
                request.phoneId(),
                request.appearance(),
                request.batteryHealth(),
                request.screenDamaged(),
                request.canBoot()
        );

        int estimatedPrice = evaluationService.evaluate(phone, evalRequest).estimatedPrice();
        long id = idGenerator.getAndIncrement();

        RecycleOrder order = new RecycleOrder(
                id,
                request.phoneId(),
                request.sellerName(),
                request.contact(),
                request.address(),
                request.latitude(),
                request.longitude(),
                estimatedPrice,
                "待确认",
                LocalDateTime.now()
        );

        orders.put(id, order);
        return order;
    }

    public List<RecycleOrder> listOrders() {
        return orders.values().stream().sorted((a, b) -> Long.compare(b.getId(), a.getId())).toList();
    }

    public Optional<RecycleOrder> updateStatus(Long orderId, String status) {
        RecycleOrder order = orders.get(orderId);
        if (order == null) {
            return Optional.empty();
        }
        order.setStatus(status);
        return Optional.of(order);
    }
}
