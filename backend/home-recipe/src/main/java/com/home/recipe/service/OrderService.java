package com.home.recipe.service;

import com.home.recipe.common.PageResult;
import com.home.recipe.common.ResultCode;
import com.home.recipe.dto.request.OrderRequest;
import com.home.recipe.dto.response.OrderResponse;
import com.home.recipe.entity.Order;
import com.home.recipe.entity.OrderItem;
import com.home.recipe.entity.Recipe;
import com.home.recipe.exception.BusinessException;
import com.home.recipe.repository.OrderRepository;
import com.home.recipe.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RecipeRepository recipeRepository;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // Generate order number
        String orderNo = generateOrderNo();

        // Create order
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setGuestName(request.getGuestName());
        order.setGuestPhone(request.getGuestPhone());
        order.setTableNumber(request.getTableNumber());
        order.setRemark(request.getRemark());
        order.setStatus(Order.OrderStatus.PENDING);

        // Process order items
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            Recipe recipe = recipeRepository.findById(itemRequest.getRecipeId())
                    .orElseThrow(() -> new BusinessException(ResultCode.RECIPE_NOT_FOUND,
                            "Recipe not found: " + itemRequest.getRecipeId()));

            if (!recipe.getIsAvailable()) {
                throw new BusinessException(ResultCode.RECIPE_NOT_AVAILABLE,
                        "Recipe [" + recipe.getName() + "] is not available");
            }

            OrderItem item = new OrderItem();
            item.setRecipeId(recipe.getId());
            item.setRecipeName(recipe.getName());
            item.setPrice(recipe.getPrice() != null ? recipe.getPrice() : BigDecimal.ZERO);
            item.setQuantity(itemRequest.getQuantity() != null ? itemRequest.getQuantity() : 1);
            item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            item.setRemark(itemRequest.getRemark());
            item.setOrder(order);

            order.getItems().add(item);
            totalAmount = totalAmount.add(item.getSubtotal());
        }

        order.setTotalAmount(totalAmount);
        Order saved = orderRepository.save(order);

        log.info("Order created: {} with {} items, total: {}", orderNo, saved.getItems().size(), totalAmount);

        return OrderResponse.from(saved);
    }

    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ORDER_NOT_FOUND));
        return OrderResponse.from(order);
    }

    public OrderResponse getOrderByOrderNo(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException(ResultCode.ORDER_NOT_FOUND));
        return OrderResponse.from(order);
    }

    public PageResult<OrderResponse> getOrders(Integer page, Integer size, Order.OrderStatus status) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Order> orderPage;
        if (status != null) {
            orderPage = orderRepository.findByStatus(status, pageable);
        } else {
            orderPage = orderRepository.findAll(pageable);
        }

        List<OrderResponse> records = orderPage.getContent().stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());

        return PageResult.of(records, orderPage.getTotalElements(), page, size);
    }

    public List<OrderResponse> getTodayOrders() {
        return orderRepository.findTodayOrders().stream()
                .map(OrderResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ORDER_NOT_FOUND));

        order.setStatus(status);
        Order saved = orderRepository.save(order);

        log.info("Order status updated: {} -> {}", order.getOrderNo(), status);

        return OrderResponse.from(saved);
    }

    public DashboardStats getDashboardStats() {
        long todayOrders = orderRepository.countTodayOrders();
        Long todayRevenue = orderRepository.sumTodayRevenue();
        long pendingOrders = orderRepository.findTodayOrdersByStatus(Order.OrderStatus.PENDING.name()).size();
        long availableRecipes = recipeRepository.countAvailable();

        DashboardStats stats = new DashboardStats();
        stats.setTodayOrders(todayOrders);
        stats.setTodayRevenue(todayRevenue != null ? todayRevenue : 0L);
        stats.setPendingOrders(pendingOrders);
        stats.setAvailableRecipes(availableRecipes);

        return stats;
    }

    private String generateOrderNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
        return "ORD" + date + random;
    }

    @lombok.Data
    public static class DashboardStats {
        private long todayOrders;
        private long todayRevenue;
        private long pendingOrders;
        private long availableRecipes;
    }
}
