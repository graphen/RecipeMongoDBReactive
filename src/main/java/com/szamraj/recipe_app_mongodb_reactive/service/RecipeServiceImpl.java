package com.szamraj.recipe_app_mongodb_reactive.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.converter.RecipeCommandToRecipe;
import com.szamraj.recipe_app_mongodb_reactive.converter.RecipeToRecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Recipe;
import com.szamraj.recipe_app_mongodb_reactive.repository.IngredientRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.RecipeRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.UnitOfMeasureRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final RecipeToRecipeCommand toCommand;
    private final RecipeCommandToRecipe toModel;

    public RecipeServiceImpl(RecipeRepository recipeRepository,
    						 IngredientRepository ingredientRepository,
    						 UnitOfMeasureRepository unitOfMeasureRepository,
                             RecipeToRecipeCommand toCommand,
                             RecipeCommandToRecipe toModel) {
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
        this.unitOfMeasureRepository = unitOfMeasureRepository;
        this.toCommand = toCommand;
        this.toModel = toModel;
    }

    @Override
    public Flux<RecipeCommand> getAllRecipes() {
        return recipeRepository.findAll()
                .map(toCommand::convert);
    }

    @Override
    public Mono<RecipeCommand> findRecipeById(String id) {
        return recipeRepository.findById(id)
                .map(recipe -> {
                    RecipeCommand rc = toCommand.convert(recipe);
                    // enrich each ingredient
                    rc.getRecipeIngredients().forEach(ri -> {
                        if (ri.getIngredientId() != null) {
                            ingredientRepository.findById(ri.getIngredientId())
                                    .subscribe(ingredient -> ri.setIngredientDescription(ingredient.getDescription()));
                        }
                        if (ri.getUnitOfMeasureId() != null) {
                            unitOfMeasureRepository.findById(ri.getUnitOfMeasureId())
                                    .subscribe(uom -> ri.setUnitOfMeasureDescription(uom.getDescription()));
                        }
                    });
                    return rc;
                });
    }

    @Override
    public Mono<RecipeCommand> saveRecipe(RecipeCommand command) {
        if (command == null) return Mono.error(new IllegalArgumentException("Recipe command cannot be null"));
        if (command.getDescription() == null || command.getDescription().trim().isEmpty())
            return Mono.error(new IllegalArgumentException("Recipe description cannot be empty"));

        Recipe recipe = toModel.convert(command);
        return recipeRepository.save(recipe)
                .map(toCommand::convert)
                .doOnNext(saved -> log.info("Saved recipe with id: {}", saved.getId()));
    }

    @Override
    public Mono<Void> deleteRecipeById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Recipe ID cannot be null"));
        return recipeRepository.existsById(id)
                .flatMap(exists -> exists
                        ? recipeRepository.deleteById(id)
                        : Mono.error(new RuntimeException("Recipe with ID " + id + " not found")));
    }

    @Override
    public Mono<Boolean> hasRecipeIngredients(String id) {
        if (id == null) {
            return Mono.just(false);
        }

        return recipeRepository.findById(id)
                .map(recipe -> !recipe.getRecipeIngredients().isEmpty())
                .defaultIfEmpty(false);
    }

    @Override
    public Mono<Long> getIngredientCountForRecipe(String id) {
        if (id == null) {
            return Mono.just(0L);
        }

        return recipeRepository.findById(id)
                .map(recipe -> (long) recipe.getRecipeIngredients().size())
                .defaultIfEmpty(0L);
    }
}
