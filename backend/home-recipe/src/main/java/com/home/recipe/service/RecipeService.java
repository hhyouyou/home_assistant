package com.home.recipe.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.home.recipe.common.PageResult;
import com.home.recipe.common.ResultCode;
import com.home.recipe.dto.request.RecipeRequest;
import com.home.recipe.dto.response.RecipeResponse;
import com.home.recipe.entity.Recipe;
import com.home.recipe.entity.User;
import com.home.recipe.exception.BusinessException;
import com.home.recipe.repository.RecipeRepository;
import com.home.recipe.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Transactional
    public RecipeResponse createRecipe(RecipeRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));

        Recipe recipe = new Recipe();
        mapRequestToEntity(request, recipe);
        recipe.setCreatedBy(user);

        Recipe saved = recipeRepository.save(recipe);
        log.info("Recipe created: {} by user {}", saved.getName(), userId);

        return RecipeResponse.from(saved);
    }

    @Transactional
    public RecipeResponse updateRecipe(Long id, RecipeRequest request, Long userId) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.RECIPE_NOT_FOUND));

        // Delete old image if changed
        if (recipe.getImageUrl() != null && !recipe.getImageUrl().equals(request.getImageUrl())) {
            fileStorageService.deleteFile(recipe.getImageUrl());
        }

        mapRequestToEntity(request, recipe);

        Recipe saved = recipeRepository.save(recipe);
        log.info("Recipe updated: {} by user {}", saved.getName(), userId);

        return RecipeResponse.from(saved);
    }

    @Transactional
    public void deleteRecipe(Long id, Long userId) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.RECIPE_NOT_FOUND));

        // Delete associated image
        if (recipe.getImageUrl() != null) {
            fileStorageService.deleteFile(recipe.getImageUrl());
        }

        recipeRepository.delete(recipe);
        log.info("Recipe deleted: {} by user {}", recipe.getName(), userId);
    }

    public RecipeResponse getRecipeById(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.RECIPE_NOT_FOUND));

        // Increment view count
        recipe.setViewCount(recipe.getViewCount() + 1);
        recipeRepository.save(recipe);

        return RecipeResponse.from(recipe);
    }

    public PageResult<RecipeResponse> getRecipes(Integer page, Integer size, String category, String keyword, Boolean availableOnly) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Recipe> recipePage;

        if (Boolean.TRUE.equals(availableOnly)) {
            recipePage = recipeRepository.findAvailableRecipes(category, keyword, pageable);
        } else {
            recipePage = recipeRepository.findAll(pageable);
        }

        List<RecipeResponse> records = recipePage.getContent().stream()
                .map(RecipeResponse::from)
                .collect(Collectors.toList());

        return PageResult.of(records, recipePage.getTotalElements(), page, size);
    }

    @Transactional
    public RecipeResponse toggleAvailability(Long id, Long userId) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.RECIPE_NOT_FOUND));

        recipe.setIsAvailable(!recipe.getIsAvailable());
        Recipe saved = recipeRepository.save(recipe);

        log.info("Recipe availability toggled: {} -> {} by user {}", saved.getName(), saved.getIsAvailable(), userId);

        return RecipeResponse.from(saved);
    }

    public List<String> getCategories() {
        return recipeRepository.findAll().stream()
                .map(Recipe::getCategory)
                .filter(c -> c != null && !c.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    private void mapRequestToEntity(RecipeRequest request, Recipe recipe) {
        recipe.setName(request.getName());
        recipe.setDescription(request.getDescription());
        recipe.setPrice(request.getPrice());
        recipe.setImageUrl(request.getImageUrl());
        recipe.setCategory(request.getCategory());
        recipe.setTags(request.getTags());
        recipe.setDifficulty(request.getDifficulty());
        recipe.setPrepTime(request.getPrepTime());
        recipe.setCookTime(request.getCookTime());
        recipe.setServings(request.getServings());
        recipe.setIsAvailable(request.getIsAvailable());

        // Convert lists to JSON
        try {
            if (request.getIngredients() != null) {
                recipe.setIngredients(objectMapper.writeValueAsString(request.getIngredients()));
            }
            if (request.getSteps() != null) {
                recipe.setSteps(objectMapper.writeValueAsString(request.getSteps()));
            }
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize ingredients or steps", e);
        }
    }
}
