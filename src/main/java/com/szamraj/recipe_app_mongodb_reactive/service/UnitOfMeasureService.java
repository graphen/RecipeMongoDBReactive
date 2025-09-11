package com.szamraj.recipe_app_mongodb_reactive.service;

import com.szamraj.recipe_app_mongodb_reactive.command.UnitOfMeasureCommand;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UnitOfMeasureService {
	public Flux<UnitOfMeasureCommand> getAllUnitsOfMeasure();
	public Mono<UnitOfMeasureCommand> findUnitOfMeasureById(String id);
	public Mono<UnitOfMeasureCommand> findUnitOfMeasureByDescription(String description);
	public Mono<UnitOfMeasureCommand> saveUnitOfMeasure(UnitOfMeasureCommand unitOfMeasureCommand);
	public Mono<Void> deleteUnitOfMeasureById(String id);
	public Mono<Boolean> isUnitOfMeasureUsedInRecipes(String id);
	public Mono<Long> getRecipeIngredientCountForUnitOfMeasure(String id);
}
