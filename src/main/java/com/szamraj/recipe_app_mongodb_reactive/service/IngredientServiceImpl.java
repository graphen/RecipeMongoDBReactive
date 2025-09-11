package com.szamraj.recipe_app_mongodb_reactive.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.szamraj.recipe_app_mongodb_reactive.command.IngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.converter.IngredientCommandToIngredient;
import com.szamraj.recipe_app_mongodb_reactive.converter.IngredientToIngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Ingredient;
import com.szamraj.recipe_app_mongodb_reactive.repository.IngredientRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.RecipeRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;
    private final IngredientToIngredientCommand ingredientToIngredientCommand;
    private final IngredientCommandToIngredient ingredientCommandToIngredient;

    public IngredientServiceImpl(IngredientRepository ingredientRepository,
                                 RecipeRepository recipeRepository,
                                 IngredientToIngredientCommand ingredientToIngredientCommand,
                                 IngredientCommandToIngredient ingredientCommandToIngredient) {
        this.ingredientRepository = ingredientRepository;
        this.recipeRepository = recipeRepository;
        this.ingredientToIngredientCommand = ingredientToIngredientCommand;
        this.ingredientCommandToIngredient = ingredientCommandToIngredient;
    }

    @Override
    public Flux<IngredientCommand> getAllIngredients() {
        log.info("Getting all ingredients");
        return ingredientRepository.findAll()
                .map(ingredientToIngredientCommand::convert);
    }

    @Override
    public Mono<IngredientCommand> findIngredientById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Ingredient ID cannot be null"));
        log.info("Finding ingredient with id: {}", id);
        return ingredientRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Ingredient with ID " + id + " not found")))
                .map(ingredientToIngredientCommand::convert);
    }

    @Override
    public Mono<IngredientCommand> saveIngredient(IngredientCommand ingredientCommand) {
        if (ingredientCommand == null) return Mono.error(new IllegalArgumentException("Ingredient command cannot be null"));
        if (ingredientCommand.getDescription() == null || ingredientCommand.getDescription().trim().isEmpty())
            return Mono.error(new IllegalArgumentException("Ingredient description cannot be empty"));

        log.info("Saving ingredient...");
        Ingredient ingredient = ingredientCommandToIngredient.convert(ingredientCommand);

        // Log BEFORE save to see if ID is null (new) or existing
        log.info("Ingredient before save: id='{}', desc='{}'", ingredient.getId(), ingredient.getDescription());

        return ingredientRepository.save(ingredient)
                .doOnNext(saved -> log.info("Ingredient after save: id='{}', desc='{}'", saved.getId(), saved.getDescription()))
                .map(ingredientToIngredientCommand::convert);
    }

    @Override
    public Mono<Void> deleteIngredientById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Ingredient ID cannot be null"));
        log.info("Deleting ingredient with id: {}", id);

        return isIngredientUsedInRecipes(id)
                .flatMap(used -> {
                    if (used) {
                        return getRecipeCountForIngredient(id)
                                .flatMap(count -> Mono.error(new IllegalStateException(
                                        "Cannot delete ingredient. It is used in " + count + " recipe(s).")));
                    } else {
                        return ingredientRepository.deleteById(id);
                    }
                });
    }

    @Override
    public Mono<Boolean> isIngredientUsedInRecipes(String id) {
        return recipeRepository.countByIngredientId(id).map(count -> count > 0);
    }

    @Override
    public Mono<Long> getRecipeCountForIngredient(String id) {
        return recipeRepository.countByIngredientId(id);
    }
}
