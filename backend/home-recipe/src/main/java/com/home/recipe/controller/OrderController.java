package com.home.recipe.controller;

import com.home.recipe.common.PageResult;
import com.home.recipe.common.Result;
import com.home.recipe.dto.request.OrderRequest;
import com.home.recipe.dto.response.OrderResponse;
import com.home.recipe.entity.Order;
import com.home.recipe.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse order = orderService.createOrder(request);
        return Result.success("Order created successfully", order);
    }

    @GetMapping
    public Result<PageResult<OrderResponse>> getOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {

        Order.OrderStatus orderStatus = status != null ? Order.OrderStatus.valueOf(status) : null;
        PageResult<OrderResponse> result = orderService.getOrders(page, size, orderStatus);
        return Result.success(result);
    }

    @GetMapping("/today")
    public Result<List<OrderResponse>> getTodayOrders() {
        List<OrderResponse> orders = orderService.getTodayOrders();
        return Result.success(orders);
    }

    @GetMapping("/{id}")
    public Result<OrderResponse> getOrderById(@PathVariable Long id) {
        OrderResponse order = orderService.getOrderById(id);
        return Result.success(order);
    }

    @PatchMapping("/{id}/status")
    public Result<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status);
        OrderResponse order = orderService.updateOrderStatus(id, orderStatus);
        return Result.success(order);
    }

    @GetMapping("/stats")
    public Result<OrderService.DashboardStats> getDashboardStats() {
        OrderService.DashboardStats stats = orderService.getDashboardStats();
        return Result.success(stats);
    }
}
