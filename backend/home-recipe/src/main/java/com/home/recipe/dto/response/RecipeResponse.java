package com.home.recipe.dto.response;

import com.home.recipe.entity.Recipe;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RecipeResponse {

    private Long id;
    private String name;
    private String description;
    private String ingredients;
    private String steps;
    private BigDecimal price;
    private String imageUrl;
    private String category;
    private String tags;
    private Integer difficulty;
    private Integer prepTime;
    private Integer cookTime;
    private Integer servings;
    private Boolean isAvailable;
    private Integer viewCount;
    private String createdBy;
    private LocalDateTime createdAt;

    public static RecipeResponse from(Recipe recipe) {
        RecipeResponse response = new RecipeResponse();
        response.setId(recipe.getId());
        response.setName(recipe.getName());
        response.setDescription(recipe.getDescription());
        response.setIngredients(recipe.getIngredients());
        response.setSteps(recipe.getSteps());
        response.setPrice(recipe.getPrice());
        response.setImageUrl(recipe.getImageUrl());
        response.setCategory(recipe.getCategory());
        response.setTags(recipe.getTags());
        response.setDifficulty(recipe.getDifficulty());
        response.setPrepTime(recipe.getPrepTime());
        response.setCookTime(recipe.getCookTime());
        response.setServings(recipe.getServings());
        response.setIsAvailable(recipe.getIsAvailable());
        response.setViewCount(recipe.getViewCount());
        if (recipe.getCreatedBy() != null) {
            response.setCreatedBy(recipe.getCreatedBy().getNickname());
        }
        response.setCreatedAt(recipe.getCreatedAt());
        return response;
    }
}
