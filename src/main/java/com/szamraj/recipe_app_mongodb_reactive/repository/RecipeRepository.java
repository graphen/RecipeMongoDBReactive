package com.szamraj.recipe_app_mongodb_reactive.repository;

import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.szamraj.recipe_app_mongodb_reactive.model.Recipe;

import reactor.core.publisher.Mono;

public interface RecipeRepository extends ReactiveMongoRepository<Recipe, String> {
	
    // All methods must return reactive types
    @Query(value = "{ 'recipeIngredients.ingredient.id': ?0 }")
    Mono<Boolean> existsByIngredientId(String ingredientId);

    @Query(value = "{ 'recipeIngredients.unitOfMeasure.id': ?0 }")
    Mono<Boolean> existsByUnitOfMeasureId(String unitId);

    @Query(value = "{ 'recipeIngredients.ingredient.id': ?0 }", count = true)
    Mono<Long> countByIngredientId(String ingredientId);

    @Query(value = "{ 'recipeIngredients.unitOfMeasure.id': ?0 }", count = true)
    Mono<Long> countByUnitOfMeasureId(String unitId);

    @Query(value = "{ 'recipeIngredients.recipe.id': ?0 }", count = true)
    Mono<Long> countByRecipeId(String recipeId);

    @Query(value = "{ 'categories.id': ?0 }", count = true)
    Mono<Long> countByCategoriesId(String categoryId);

}
