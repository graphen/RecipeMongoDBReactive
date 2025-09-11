package com.szamraj.recipe_app_mongodb_reactive.service;

import com.szamraj.recipe_app_mongodb_reactive.command.CategoryCommand;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CategoryService {
	public Flux<CategoryCommand> getAllCategories();
	public Mono<CategoryCommand> findCategoryById(String id);
	public Mono<CategoryCommand> findCategoryByDescription(String description);
	public Mono<CategoryCommand> saveCategory(CategoryCommand categoryCommand);
	public Mono<Void> deleteCategoryById(String id);
	public Mono<Boolean> isCategoryUsedInRecipes(String id);
	public Mono<Long> getRecipeCountForCategory(String id);
}
