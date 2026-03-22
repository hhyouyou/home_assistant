package com.home.recipe.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {

    private String guestName;

    private String guestPhone;

    private String tableNumber;

    private String remark;

    @NotEmpty(message = "Order items cannot be empty")
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        private Long recipeId;
        private Integer quantity = 1;
        private String remark;
    }
}
