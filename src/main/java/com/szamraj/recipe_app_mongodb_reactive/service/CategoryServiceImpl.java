package com.szamraj.recipe_app_mongodb_reactive.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.szamraj.recipe_app_mongodb_reactive.command.CategoryCommand;
import com.szamraj.recipe_app_mongodb_reactive.converter.CategoryCommandToCategory;
import com.szamraj.recipe_app_mongodb_reactive.converter.CategoryToCategoryCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Category;
import com.szamraj.recipe_app_mongodb_reactive.repository.CategoryRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.RecipeRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final RecipeRepository recipeRepository;
    private final CategoryToCategoryCommand categoryToCategoryCommand;
    private final CategoryCommandToCategory categoryCommandToCategory;

    public CategoryServiceImpl(CategoryRepository categoryRepository,
                               RecipeRepository recipeRepository,
                               CategoryToCategoryCommand categoryToCategoryCommand,
                               CategoryCommandToCategory categoryCommandToCategory) {
        this.categoryRepository = categoryRepository;
        this.recipeRepository = recipeRepository;
        this.categoryToCategoryCommand = categoryToCategoryCommand;
        this.categoryCommandToCategory = categoryCommandToCategory;
    }

    @Override
    public Flux<CategoryCommand> getAllCategories() {
        log.info("Getting all categories");
        return categoryRepository.findAll()
                .map(categoryToCategoryCommand::convert); // synchronous converter
    }

    @Override
    public Mono<CategoryCommand> findCategoryById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Category ID cannot be null"));

        log.info("Finding category with id: {}", id);
        return categoryRepository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Category with ID " + id + " not found")))
                .map(categoryToCategoryCommand::convert);
    }

    @Override
    public Mono<CategoryCommand> findCategoryByDescription(String description) {
        if (description == null) return Mono.error(new IllegalArgumentException("Category description cannot be null"));

        log.info("Finding category with description: {}", description);
        return categoryRepository.findByDescription(description)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Category with description " + description + " not found")))
                .map(categoryToCategoryCommand::convert);
    }

    @Override
    public Mono<CategoryCommand> saveCategory(CategoryCommand categoryCommand) {
        if (categoryCommand == null) return Mono.error(new IllegalArgumentException("Category command cannot be null"));
        if (categoryCommand.getDescription() == null || categoryCommand.getDescription().trim().isEmpty())
            return Mono.error(new IllegalArgumentException("Category description cannot be empty"));

        log.info("Saving category...");
        Category category = categoryCommandToCategory.convert(categoryCommand);
        log.info("Converted Category ID before save: {}", category.getId());

        return categoryRepository.save(category)
                .map(categoryToCategoryCommand::convert)
                .doOnNext(saved -> log.info("Saved category with id: {}", saved.getId()));
    }

    @Override
    public Mono<Void> deleteCategoryById(String id) {
        if (id == null) return Mono.error(new IllegalArgumentException("Category ID cannot be null"));

        log.info("Deleting category with id: {}", id);
        return isCategoryUsedInRecipes(id)
                .flatMap(used -> {
                    if (used) {
                        return getRecipeCountForCategory(id)
                                .flatMap(count -> Mono.error(new IllegalStateException(
                                        "Cannot delete category. It is used in " + count + " recipe(s).")));
                    } else {
                        return categoryRepository.deleteById(id);
                    }
                });
    }

    @Override
    public Mono<Boolean> isCategoryUsedInRecipes(String id) {
        return recipeRepository.countByCategoriesId(id)
                .map(count -> count > 0);
    }

    @Override
    public Mono<Long> getRecipeCountForCategory(String id) {
        return recipeRepository.countByCategoriesId(id);
    }
}
