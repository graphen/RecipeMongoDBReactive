package com.szamraj.recipe_app_mongodb_reactive.service;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.command.RecipeIngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.converter.RecipeCommandToRecipe;
import com.szamraj.recipe_app_mongodb_reactive.converter.RecipeToRecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Recipe;
import com.szamraj.recipe_app_mongodb_reactive.model.RecipeIngredient;
import com.szamraj.recipe_app_mongodb_reactive.model.Ingredient;
import com.szamraj.recipe_app_mongodb_reactive.model.UnitOfMeasure;
import com.szamraj.recipe_app_mongodb_reactive.repository.IngredientRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.RecipeRepository;
import com.szamraj.recipe_app_mongodb_reactive.repository.UnitOfMeasureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Recipe Service Implementation Tests")
class RecipeServiceImplTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private UnitOfMeasureRepository unitOfMeasureRepository;

    @Mock
    private RecipeToRecipeCommand toCommand;

    @Mock
    private RecipeCommandToRecipe toModel;

    private RecipeServiceImpl recipeService;

    @BeforeEach
    void setUp() {
        recipeService = new RecipeServiceImpl(
                recipeRepository,
                ingredientRepository,
                unitOfMeasureRepository,
                toCommand,
                toModel
        );
    }

    @Test
    @DisplayName("Should get all recipes successfully")
    void getAllRecipes_ShouldReturnAllRecipes() {
        // Given
        Recipe recipe1 = new Recipe();
        recipe1.setId("1");
        recipe1.setDescription("Recipe 1");

        Recipe recipe2 = new Recipe();
        recipe2.setId("2");
        recipe2.setDescription("Recipe 2");

        RecipeCommand command1 = new RecipeCommand();
        command1.setId("1");
        command1.setDescription("Recipe 1");

        RecipeCommand command2 = new RecipeCommand();
        command2.setId("2");
        command2.setDescription("Recipe 2");

        when(recipeRepository.findAll()).thenReturn(Flux.just(recipe1, recipe2));
        when(toCommand.convert(recipe1)).thenReturn(command1);
        when(toCommand.convert(recipe2)).thenReturn(command2);

        // When & Then
        StepVerifier.create(recipeService.getAllRecipes())
                .expectNext(command1)
                .expectNext(command2)
                .verifyComplete();

        verify(recipeRepository).findAll();
        verify(toCommand, times(2)).convert(any(Recipe.class));
    }

    @Test
    @DisplayName("Should get empty flux when no recipes exist")
    void getAllRecipes_WhenNoRecipes_ShouldReturnEmptyFlux() {
        // Given
        when(recipeRepository.findAll()).thenReturn(Flux.empty());

        // When & Then
        StepVerifier.create(recipeService.getAllRecipes())
                .verifyComplete();

        verify(recipeRepository).findAll();
        verifyNoInteractions(toCommand);
    }

    @Test
    @DisplayName("Should find recipe by id successfully")
    void findRecipeById_WithValidId_ShouldReturnRecipe() {
        // Given
        String recipeId = "recipe-123";
        Recipe recipe = createRecipeWithIngredients();
        RecipeCommand recipeCommand = createRecipeCommandWithIngredients();
        Ingredient ingredient = createIngredient("ingredient-1", "Tomato");
        UnitOfMeasure uom = createUnitOfMeasure("uom-1", "cup");

        when(recipeRepository.findById(recipeId)).thenReturn(Mono.just(recipe));
        when(toCommand.convert(recipe)).thenReturn(recipeCommand);
        when(ingredientRepository.findById("ingredient-1")).thenReturn(Mono.just(ingredient));
        when(unitOfMeasureRepository.findById("uom-1")).thenReturn(Mono.just(uom));

        // When & Then
        StepVerifier.create(recipeService.findRecipeById(recipeId))
                .expectNextMatches(rc -> 
                    rc.getId().equals("recipe-123") &&
                    rc.getDescription().equals("Test Recipe") &&
                    !rc.getRecipeIngredients().isEmpty()
                )
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
        verify(toCommand).convert(recipe);
        verify(ingredientRepository).findById("ingredient-1");
        verify(unitOfMeasureRepository).findById("uom-1");
    }

    @Test
    @DisplayName("Should return empty mono when recipe not found")
    void findRecipeById_WhenRecipeNotFound_ShouldReturnEmpty() {
        // Given
        String recipeId = "non-existent";
        when(recipeRepository.findById(recipeId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(recipeService.findRecipeById(recipeId))
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
        verifyNoInteractions(toCommand, ingredientRepository, unitOfMeasureRepository);
    }

    @Test
    @DisplayName("Should handle recipe with null ingredient and UOM ids")
    void findRecipeById_WithNullIngredientAndUomIds_ShouldNotCallRepositories() {
        // Given
        String recipeId = "recipe-123";
        Recipe recipe = new Recipe();
        recipe.setId(recipeId);
        
        RecipeIngredient recipeIngredient = new RecipeIngredient();
        
        Ingredient ingredient = new Ingredient();
        UnitOfMeasure uom = new UnitOfMeasure();
        
        recipeIngredient.setIngredient(ingredient);
        recipeIngredient.setUnitOfMeasure(uom);
        recipe.setRecipeIngredients(Set.of(recipeIngredient));

        RecipeCommand recipeCommand = new RecipeCommand();
        recipeCommand.setId(recipeId);
        RecipeIngredientCommand riCommand = new RecipeIngredientCommand();
        riCommand.setIngredientId(null);
        riCommand.setUnitOfMeasureId(null);
        recipeCommand.setRecipeIngredients(List.of(riCommand));

        when(recipeRepository.findById(recipeId)).thenReturn(Mono.just(recipe));
        when(toCommand.convert(recipe)).thenReturn(recipeCommand);

        // When & Then
        StepVerifier.create(recipeService.findRecipeById(recipeId))
                .expectNext(recipeCommand)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
        verify(toCommand).convert(recipe);
        verifyNoInteractions(ingredientRepository, unitOfMeasureRepository);
    }

    @Test
    @DisplayName("Should save recipe successfully")
    void saveRecipe_WithValidCommand_ShouldSaveRecipe() {
        // Given
        RecipeCommand command = new RecipeCommand();
        command.setDescription("New Recipe");

        Recipe recipe = new Recipe();
        recipe.setDescription("New Recipe");

        Recipe savedRecipe = new Recipe();
        savedRecipe.setId("saved-id");
        savedRecipe.setDescription("New Recipe");

        RecipeCommand savedCommand = new RecipeCommand();
        savedCommand.setId("saved-id");
        savedCommand.setDescription("New Recipe");

        when(toModel.convert(command)).thenReturn(recipe);
        when(recipeRepository.save(recipe)).thenReturn(Mono.just(savedRecipe));
        when(toCommand.convert(savedRecipe)).thenReturn(savedCommand);

        // When & Then
        StepVerifier.create(recipeService.saveRecipe(command))
                .expectNext(savedCommand)
                .verifyComplete();

        verify(toModel).convert(command);
        verify(recipeRepository).save(recipe);
        verify(toCommand).convert(savedRecipe);
    }

    @Test
    @DisplayName("Should return error when saving null command")
    void saveRecipe_WithNullCommand_ShouldReturnError() {
        // When & Then
        StepVerifier.create(recipeService.saveRecipe(null))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals("Recipe command cannot be null")
                )
                .verify();

        verifyNoInteractions(toModel, recipeRepository, toCommand);
    }

    @Test
    @DisplayName("Should return error when description is null")
    void saveRecipe_WithNullDescription_ShouldReturnError() {
        // Given
        RecipeCommand command = new RecipeCommand();
        command.setDescription(null);

        // When & Then
        StepVerifier.create(recipeService.saveRecipe(command))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals("Recipe description cannot be empty")
                )
                .verify();

        verifyNoInteractions(toModel, recipeRepository, toCommand);
    }

    @Test
    @DisplayName("Should return error when description is empty")
    void saveRecipe_WithEmptyDescription_ShouldReturnError() {
        // Given
        RecipeCommand command = new RecipeCommand();
        command.setDescription("   ");

        // When & Then
        StepVerifier.create(recipeService.saveRecipe(command))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals("Recipe description cannot be empty")
                )
                .verify();

        verifyNoInteractions(toModel, recipeRepository, toCommand);
    }

    @Test
    @DisplayName("Should delete recipe successfully")
    void deleteRecipeById_WithExistingRecipe_ShouldDeleteRecipe() {
        // Given
        String recipeId = "recipe-123";
        when(recipeRepository.existsById(recipeId)).thenReturn(Mono.just(true));
        when(recipeRepository.deleteById(recipeId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(recipeService.deleteRecipeById(recipeId))
                .verifyComplete();

        verify(recipeRepository).existsById(recipeId);
        verify(recipeRepository).deleteById(recipeId);
    }

    @Test
    @DisplayName("Should return error when deleting non-existent recipe")
    void deleteRecipeById_WithNonExistentRecipe_ShouldReturnError() {
        // Given
        String recipeId = "non-existent";
        when(recipeRepository.existsById(recipeId)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(recipeService.deleteRecipeById(recipeId))
                .expectErrorMatches(throwable -> 
                    throwable instanceof RuntimeException &&
                    throwable.getMessage().equals("Recipe with ID " + recipeId + " not found")
                )
                .verify();

        verify(recipeRepository).existsById(recipeId);
        verify(recipeRepository, never()).deleteById(recipeId);
    }

    @Test
    @DisplayName("Should return error when deleting with null id")
    void deleteRecipeById_WithNullId_ShouldReturnError() {
        // When & Then
        StepVerifier.create(recipeService.deleteRecipeById(null))
                .expectErrorMatches(throwable -> 
                    throwable instanceof IllegalArgumentException &&
                    throwable.getMessage().equals("Recipe ID cannot be null")
                )
                .verify();

        verifyNoInteractions(recipeRepository);
    }

    @Test
    @DisplayName("Should return true when recipe has ingredients")
    void hasRecipeIngredients_WithIngredients_ShouldReturnTrue() {
        // Given
        String recipeId = "recipe-123";
        Recipe recipe = new Recipe();
        recipe.setId(recipeId);
        
        RecipeIngredient ingredient = new RecipeIngredient();
        recipe.setRecipeIngredients(Set.of(ingredient));

        when(recipeRepository.findById(recipeId)).thenReturn(Mono.just(recipe));

        // When & Then
        StepVerifier.create(recipeService.hasRecipeIngredients(recipeId))
                .expectNext(true)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
    }

    @Test
    @DisplayName("Should return false when recipe has no ingredients")
    void hasRecipeIngredients_WithoutIngredients_ShouldReturnFalse() {
        // Given
        String recipeId = "recipe-123";
        Recipe recipe = new Recipe();
        recipe.setId(recipeId);
        recipe.setRecipeIngredients(new HashSet<>());

        when(recipeRepository.findById(recipeId)).thenReturn(Mono.just(recipe));

        // When & Then
        StepVerifier.create(recipeService.hasRecipeIngredients(recipeId))
                .expectNext(false)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
    }

    @Test
    @DisplayName("Should return false when recipe not found")
    void hasRecipeIngredients_WithNonExistentRecipe_ShouldReturnFalse() {
        // Given
        String recipeId = "non-existent";
        when(recipeRepository.findById(recipeId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(recipeService.hasRecipeIngredients(recipeId))
                .expectNext(false)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
    }

    @Test
    @DisplayName("Should return false when recipe id is null")
    void hasRecipeIngredients_WithNullId_ShouldReturnFalse() {
        // When & Then
        StepVerifier.create(recipeService.hasRecipeIngredients(null))
                .expectNext(false)
                .verifyComplete();

        verifyNoInteractions(recipeRepository);
    }

    @Test
    @DisplayName("Should return correct ingredient count")
    void getIngredientCountForRecipe_WithIngredients_ShouldReturnCount() {
        // Given
        String recipeId = "recipe-123";
        Recipe recipe = new Recipe();
        recipe.setId(recipeId);
        
        Set<RecipeIngredient> ingredients = Set.of(
                new RecipeIngredient(),
                new RecipeIngredient(),
                new RecipeIngredient()
        );
        recipe.setRecipeIngredients(ingredients);

        when(recipeRepository.findById(recipeId)).thenReturn(Mono.just(recipe));

        // When & Then
        StepVerifier.create(recipeService.getIngredientCountForRecipe(recipeId))
                .expectNext(3L)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
    }

    @Test
    @DisplayName("Should return zero when recipe has no ingredients")
    void getIngredientCountForRecipe_WithoutIngredients_ShouldReturnZero() {
        // Given
        String recipeId = "recipe-123";
        Recipe recipe = new Recipe();
        recipe.setId(recipeId);
        recipe.setRecipeIngredients(new HashSet<>());

        when(recipeRepository.findById(recipeId)).thenReturn(Mono.just(recipe));

        // When & Then
        StepVerifier.create(recipeService.getIngredientCountForRecipe(recipeId))
                .expectNext(0L)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
    }

    @Test
    @DisplayName("Should return zero when recipe not found")
    void getIngredientCountForRecipe_WithNonExistentRecipe_ShouldReturnZero() {
        // Given
        String recipeId = "non-existent";
        when(recipeRepository.findById(recipeId)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(recipeService.getIngredientCountForRecipe(recipeId))
                .expectNext(0L)
                .verifyComplete();

        verify(recipeRepository).findById(recipeId);
    }

    @Test
    @DisplayName("Should return zero when recipe id is null")
    void getIngredientCountForRecipe_WithNullId_ShouldReturnZero() {
        // When & Then
        StepVerifier.create(recipeService.getIngredientCountForRecipe(null))
                .expectNext(0L)
                .verifyComplete();

        verifyNoInteractions(recipeRepository);
    }

    // Helper methods for creating test data
    private Recipe createRecipeWithIngredients() {
        Recipe recipe = new Recipe();
        recipe.setId("recipe-123");
        recipe.setDescription("Test Recipe");
        
        RecipeIngredient recipeIngredient = new RecipeIngredient();
        Ingredient ingredient = new Ingredient();
        ingredient.setId("ingredient-1");
        UnitOfMeasure uom = new UnitOfMeasure();
        uom.setId("uom-1");
        recipeIngredient.setIngredient(ingredient);
        recipeIngredient.setUnitOfMeasure(uom);
        recipe.setRecipeIngredients(Set.of(recipeIngredient));
        
        return recipe;
    }

    private RecipeCommand createRecipeCommandWithIngredients() {
        RecipeCommand command = new RecipeCommand();
        command.setId("recipe-123");
        command.setDescription("Test Recipe");
        
        RecipeIngredientCommand riCommand = new RecipeIngredientCommand();
        riCommand.setIngredientId("ingredient-1");
        riCommand.setUnitOfMeasureId("uom-1");
        command.setRecipeIngredients(List.of(riCommand));
        
        return command;
    }

    private Ingredient createIngredient(String id, String description) {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(id);
        ingredient.setDescription(description);
        return ingredient;
    }

    private UnitOfMeasure createUnitOfMeasure(String id, String description) {
        UnitOfMeasure uom = new UnitOfMeasure();
        uom.setId(id);
        uom.setDescription(description);
        return uom;
    }
}