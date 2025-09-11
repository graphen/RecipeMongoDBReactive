package com.szamraj.recipe_app_mongodb_reactive.service;

import com.szamraj.recipe_app_mongodb_reactive.command.IngredientCommand;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IngredientService {
	public Flux<IngredientCommand> getAllIngredients();
	public Mono<IngredientCommand> findIngredientById(String id);
	public Mono<IngredientCommand> saveIngredient(IngredientCommand ingredientCommand);
	public Mono<Void> deleteIngredientById(String id);
	public Mono<Boolean> isIngredientUsedInRecipes(String id);
	public Mono<Long> getRecipeCountForIngredient(String id);
}
