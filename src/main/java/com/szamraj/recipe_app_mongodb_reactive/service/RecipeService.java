package com.szamraj.recipe_app_mongodb_reactive.service;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeCommand;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RecipeService {
	public Flux<RecipeCommand> getAllRecipes();
	public Mono<RecipeCommand> findRecipeById(String id);
	public Mono<RecipeCommand> saveRecipe(RecipeCommand command);
	public Mono<Void> deleteRecipeById(String id);
	public Mono<Boolean> hasRecipeIngredients(String id);
	public Mono<Long> getIngredientCountForRecipe(String id);
}
