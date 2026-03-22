package com.home.recipe.controller;

import com.home.recipe.common.PageResult;
import com.home.recipe.common.Result;
import com.home.recipe.dto.request.RecipeRequest;
import com.home.recipe.dto.response.RecipeResponse;
import com.home.recipe.service.RecipeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping
    public Result<PageResult<RecipeResponse>> getRecipes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "true") Boolean availableOnly) {

        PageResult<RecipeResponse> result = recipeService.getRecipes(page, size, category, keyword, availableOnly);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<RecipeResponse> getRecipeById(@PathVariable Long id) {
        RecipeResponse recipe = recipeService.getRecipeById(id);
        return Result.success(recipe);
    }

    @PostMapping
    public Result<RecipeResponse> createRecipe(
            @Valid @RequestBody RecipeRequest request,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        RecipeResponse recipe = recipeService.createRecipe(request, userId);
        return Result.success("Recipe created successfully", recipe);
    }

    @PutMapping("/{id}")
    public Result<RecipeResponse> updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody RecipeRequest request,
            HttpServletRequest httpRequest) {

        Long userId = (Long) httpRequest.getAttribute("userId");
        RecipeResponse recipe = recipeService.updateRecipe(id, request, userId);
        return Result.success("Recipe updated successfully", recipe);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteRecipe(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        recipeService.deleteRecipe(id, userId);
        return Result.success();
    }

    @PatchMapping("/{id}/availability")
    public Result<RecipeResponse> toggleAvailability(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        RecipeResponse recipe = recipeService.toggleAvailability(id, userId);
        return Result.success(recipe);
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = recipeService.getCategories();
        return Result.success(categories);
    }
}
