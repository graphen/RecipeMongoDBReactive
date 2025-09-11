package com.szamraj.recipe_app_mongodb_reactive.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.szamraj.recipe_app_mongodb_reactive.command.UnitOfMeasureCommand;
import com.szamraj.recipe_app_mongodb_reactive.converter.UnitOfMeasureCommandToUnitOfMeasure;
import com.szamraj.recipe_app_mongodb_reactive.converter.UnitOfMeasureToUnitOfMeasureCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.UnitOfMeasure;
import com.szamraj.recipe_app_mongodb_reactive.repository.RecipeRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.UnitOfMeasureRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class UnitOfMeasureServiceImpl implements UnitOfMeasureService {

    private final UnitOfMeasureRepository uomRepository;
    private final RecipeRepository recipeRepository;
    private final UnitOfMeasureToUnitOfMeasureCommand toCommand;
    private final UnitOfMeasureCommandToUnitOfMeasure toEntity;

    public UnitOfMeasureServiceImpl(UnitOfMeasureRepository uomRepository,
                                    RecipeRepository recipeRepository,
                                    UnitOfMeasureToUnitOfMeasureCommand toCommand,
                                    UnitOfMeasureCommandToUnitOfMeasure toEntity) {
        this.uomRepository = uomRepository;
        this.recipeRepository = recipeRepository;
        this.toCommand = toCommand;
        this.toEntity = toEntity;
    }

    @Override
    public Flux<UnitOfMeasureCommand> getAllUnitsOfMeasure() {
        log.info("Getting all units of measure");
        return uomRepository.findAll()
                .map(toCommand::convert);
    }

    @Override
    public Mono<UnitOfMeasureCommand> findUnitOfMeasureById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Unit Of Measure ID cannot be null"));
        log.info("Finding unit of measure with id: {}", id);
        return uomRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Unit of Measure with ID " + id + " not found")))
                .map(toCommand::convert);
    }
    
    @Override
    public Mono<UnitOfMeasureCommand> findUnitOfMeasureByDescription(String description) {
        if (description == null) { 
        	return Mono.error(new IllegalArgumentException("Unit Of Measure ID cannot be null"));
        }
        log.info("Finding unit of measure with description: {}", description);
        return uomRepository.findByDescription(description)
                .switchIfEmpty(Mono.error(new RuntimeException("Unit of Measure with description " + description + " not found")))
                .map(toCommand::convert);
    }

    @Override
    public Mono<UnitOfMeasureCommand> saveUnitOfMeasure(UnitOfMeasureCommand command) {
        if (command == null) return Mono.error(new IllegalArgumentException("Unit Of Measure command cannot be null"));
        if (command.getDescription() == null || command.getDescription().trim().isEmpty())
            return Mono.error(new IllegalArgumentException("Unit Of Measure description cannot be empty"));

        log.info("Saving unit of measure...");
        UnitOfMeasure entity = toEntity.convert(command);
        log.info("Converted UnitOfMeasure ID before save: {}", entity.getId());

        return uomRepository.save(entity)
                .map(toCommand::convert)
                .doOnNext(saved -> log.info("Saved unit of measure with id: {}", saved.getId()));
    }

    @Override
    public Mono<Void> deleteUnitOfMeasureById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Unit Of Measure ID cannot be null"));
        log.info("Deleting unit of measure with id: {}", id);
        return isUnitOfMeasureUsedInRecipes(id)
                .flatMap(used -> {
                    if (used) {
                        return getRecipeIngredientCountForUnitOfMeasure(id)
                                .flatMap(count -> Mono.error(new IllegalStateException(
                                        "Cannot delete unit of measure. It is used in " + count + " recipe ingredient(s).")));
                    } else {
                        return uomRepository.deleteById(id);
                    }
                });
    }

    @Override
    public Mono<Boolean> isUnitOfMeasureUsedInRecipes(String id) {
        return getRecipeIngredientCountForUnitOfMeasure(id)
                .map(count -> count > 0);
    }

    @Override
    public Mono<Long> getRecipeIngredientCountForUnitOfMeasure(String id) {
        return recipeRepository.countByUnitOfMeasureId(id);
    }
}
