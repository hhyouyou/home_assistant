package com.home.recipe.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RecipeRequest {

    @NotBlank(message = "Recipe name cannot be empty")
    private String name;

    private String description;

    private List<IngredientItem> ingredients;

    private List<StepItem> steps;

    private BigDecimal price;

    private String imageUrl;

    private String category;

    private String tags;

    private Integer difficulty = 1;

    private Integer prepTime;

    private Integer cookTime;

    private Integer servings = 2;

    private Boolean isAvailable = true;

    @Data
    public static class IngredientItem {
        private String name;
        private String amount;
    }

    @Data
    public static class StepItem {
        private Integer order;
        private String content;
    }
}
