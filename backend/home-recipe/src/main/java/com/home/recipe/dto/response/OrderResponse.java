package com.home.recipe.dto.response;

import com.home.recipe.entity.Order;
import com.home.recipe.entity.OrderItem;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class OrderResponse {

    private Long id;
    private String orderNo;
    private String guestName;
    private String guestPhone;
    private String tableNumber;
    private String status;
    private BigDecimal totalAmount;
    private String remark;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrderResponse from(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setGuestName(order.getGuestName());
        response.setGuestPhone(order.getGuestPhone());
        response.setTableNumber(order.getTableNumber());
        response.setStatus(order.getStatus().name());
        response.setTotalAmount(order.getTotalAmount());
        response.setRemark(order.getRemark());
        response.setItems(order.getItems().stream()
                .map(OrderItemResponse::from)
                .collect(Collectors.toList()));
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        return response;
    }

    @Data
    public static class OrderItemResponse {
        private Long id;
        private Long recipeId;
        private String recipeName;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
        private String remark;

        public static OrderItemResponse from(OrderItem item) {
            OrderItemResponse response = new OrderItemResponse();
            response.setId(item.getId());
            response.setRecipeId(item.getRecipeId());
            response.setRecipeName(item.getRecipeName());
            response.setPrice(item.getPrice());
            response.setQuantity(item.getQuantity());
            response.setSubtotal(item.getSubtotal());
            response.setRemark(item.getRemark());
            return response;
        }
    }
}
