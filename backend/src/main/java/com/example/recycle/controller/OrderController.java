package com.example.recycle.controller;

import com.example.recycle.model.CreateOrderRequest;
import com.example.recycle.model.RecycleOrder;
import com.example.recycle.service.OrderService;
import com.example.recycle.service.PhoneService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final PhoneService phoneService;
    private final OrderService orderService;

    public OrderController(PhoneService phoneService, OrderService orderService) {
        this.phoneService = phoneService;
        this.orderService = orderService;
    }

    @PostMapping
    public RecycleOrder createOrder(@Valid @RequestBody CreateOrderRequest request) {
        var phone = phoneService.getById(request.phoneId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "手机型号不存在"));
        return orderService.createOrder(phone, request);
    }

    @GetMapping
    public List<RecycleOrder> listOrders() {
        return orderService.listOrders();
    }

    @PatchMapping("/{orderId}/status")
    public RecycleOrder updateStatus(@PathVariable Long orderId, @RequestBody Map<String, @NotBlank String> body) {
        String status = body.getOrDefault("status", "");
        if (status.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "状态不能为空");
        }
        return orderService.updateStatus(orderId, status)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
    }
}
