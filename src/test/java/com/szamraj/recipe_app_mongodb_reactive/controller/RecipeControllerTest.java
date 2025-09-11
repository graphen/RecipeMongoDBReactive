package com.szamraj.recipe_app_mongodb_reactive.controller;

import com.szamraj.recipe_app_mongodb_reactive.command.*;
import com.szamraj.recipe_app_mongodb_reactive.model.Difficulty;
import com.szamraj.recipe_app_mongodb_reactive.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeControllerTest {

    @Mock
    RecipeService recipeService;

    @Mock
    IngredientService ingredientService;

    @Mock
    UnitOfMeasureService unitOfMeasureService;

    @Mock
    CategoryService categoryService;

    @Mock
    BindingResult bindingResult;

    @Mock
    FilePart filePart;

    RecipeController recipeController;
    Model model;

    @BeforeEach
    void setUp() {
        recipeController = new RecipeController(recipeService, ingredientService, 
                                               unitOfMeasureService, categoryService);
        model = new ConcurrentModel();
    }

    // ===== LIST RECIPES TESTS =====
    
    @Test
    void testListRecipes() {
        // Given
        List<RecipeCommand> recipes = List.of(
            createRecipeCommand("1", "Recipe 1"),
            createRecipeCommand("2", "Recipe 2")
        );
        when(recipeService.getAllRecipes()).thenReturn(Flux.fromIterable(recipes));

        // When
        String viewName = recipeController.listRecipes(model);

        // Then
        assertEquals("recipes/list", viewName);
        verify(recipeService).getAllRecipes();
        assertTrue(model.containsAttribute("recipes"));
    }

    // ===== SHOW RECIPE DETAIL TESTS =====

    @Test
    void testShowRecipe() {
        // Given
        String recipeId = "1";
        RecipeCommand recipe = createRecipeCommand(recipeId, "Test Recipe");
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.just(recipe));
        when(recipeService.getIngredientCountForRecipe(recipeId)).thenReturn(Mono.just(3L));

        // When
        Mono<String> result = recipeController.showRecipe(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/detail")
            .verifyComplete();

        verify(recipeService).findRecipeById(recipeId);
        verify(recipeService).getIngredientCountForRecipe(recipeId);
    }

    @Test
    void testShowRecipeNotFound() {
        // Given
        String recipeId = "999";
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.error(new RuntimeException("Recipe not found")));
        when(recipeService.getIngredientCountForRecipe(recipeId)).thenReturn(Mono.just(0L));

        // When
        Mono<String> result = recipeController.showRecipe(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/error")
            .verifyComplete();
    }

    // ===== CREATE RECIPE FORM TESTS =====

    @Test
    void testShowCreateForm() {
        // Given
        when(ingredientService.getAllIngredients()).thenReturn(Flux.just(new IngredientCommand()));
        when(unitOfMeasureService.getAllUnitsOfMeasure()).thenReturn(Flux.just(new UnitOfMeasureCommand()));
        when(categoryService.getAllCategories()).thenReturn(Flux.just(new CategoryCommand()));
        
        // When
        Mono<String> result = recipeController.showCreateForm(model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/form")
            .verifyComplete();

        verify(ingredientService).getAllIngredients();
        verify(unitOfMeasureService).getAllUnitsOfMeasure();
        verify(categoryService).getAllCategories();
    }

    // ===== EDIT RECIPE FORM TESTS =====

    @Test
    void testShowEditForm() {
        // Given
        String recipeId = "1";
        RecipeCommand recipe = createRecipeCommand(recipeId, "Test Recipe");
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.just(recipe));
        when(ingredientService.getAllIngredients()).thenReturn(Flux.just(new IngredientCommand()));
        when(unitOfMeasureService.getAllUnitsOfMeasure()).thenReturn(Flux.just(new UnitOfMeasureCommand()));
        when(categoryService.getAllCategories()).thenReturn(Flux.just(new CategoryCommand()));

        // When
        Mono<String> result = recipeController.showEditForm(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/form")
            .verifyComplete();

        verify(recipeService).findRecipeById(recipeId);
    }

    @Test
    void testShowEditFormRecipeNotFound() {
        // Given
        String recipeId = "999";
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.error(new RuntimeException("Recipe not found")));

        // When
        Mono<String> result = recipeController.showEditForm(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/error")
            .verifyComplete();
    }

    // ===== SAVE RECIPE TESTS =====

    @Test
    void testSaveNewRecipeSuccess() {
        // Given
        RecipeCommand recipeCommand = createRecipeCommand(null, "New Recipe");
        RecipeCommand savedRecipe = createRecipeCommand("1", "New Recipe");
        
        when(bindingResult.hasErrors()).thenReturn(false);
        when(recipeService.saveRecipe(any(RecipeCommand.class))).thenReturn(Mono.just(savedRecipe));

        // When
        Mono<String> result = recipeController.saveRecipe(recipeCommand, bindingResult, null, model);

        // Then
        StepVerifier.create(result)
            .expectNext("redirect:/recipes/1")
            .verifyComplete();

        verify(recipeService).saveRecipe(recipeCommand);
    }

    @Test
    void testSaveRecipeWithValidationErrors() {
        // Given
        RecipeCommand recipeCommand = createRecipeCommand("1", "Test Recipe");
        when(bindingResult.hasErrors()).thenReturn(true);
        when(ingredientService.getAllIngredients()).thenReturn(Flux.just(new IngredientCommand()));
        when(unitOfMeasureService.getAllUnitsOfMeasure()).thenReturn(Flux.just(new UnitOfMeasureCommand()));
        when(categoryService.getAllCategories()).thenReturn(Flux.just(new CategoryCommand()));

        // When
        Mono<String> result = recipeController.saveRecipe(recipeCommand, bindingResult, null, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/form")
            .verifyComplete();

        verify(recipeService, never()).saveRecipe(any());
    }

    @Test
    void testSaveRecipeWithImageUpload() {
        // Given
        RecipeCommand recipeCommand = createRecipeCommand(null, "New Recipe");
        RecipeCommand savedRecipe = createRecipeCommand("1", "New Recipe");
        byte[] imageData = "test image data".getBytes();
        
        DataBuffer dataBuffer = new DefaultDataBufferFactory().wrap(imageData);
        when(filePart.filename()).thenReturn("test.jpg");
        when(filePart.content()).thenReturn(Flux.just(dataBuffer));
        
        when(bindingResult.hasErrors()).thenReturn(false);
        when(recipeService.saveRecipe(any(RecipeCommand.class))).thenReturn(Mono.just(savedRecipe));

        // When
        Mono<String> result = recipeController.saveRecipe(recipeCommand, bindingResult, filePart, model);

        // Then
        StepVerifier.create(result)
            .expectNext("redirect:/recipes/1")
            .verifyComplete();

        verify(recipeService).saveRecipe(argThat(recipe -> recipe.getImage() != null));
    }

    // ===== DELETE CONFIRMATION TESTS =====

    @Test
    void testShowDeleteConfirmation() {
        // Given
        String recipeId = "1";
        RecipeCommand recipe = createRecipeCommand(recipeId, "Test Recipe");
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.just(recipe));
        when(recipeService.getIngredientCountForRecipe(recipeId)).thenReturn(Mono.just(0L));
        when(recipeService.hasRecipeIngredients(recipeId)).thenReturn(Mono.just(false));

        // When
        Mono<String> result = recipeController.showDeleteConfirmation(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/delete")
            .verifyComplete();

        verify(recipeService).findRecipeById(recipeId);
        verify(recipeService).getIngredientCountForRecipe(recipeId);
        verify(recipeService).hasRecipeIngredients(recipeId);
    }

    @Test
    void testShowDeleteConfirmationRecipeNotFound() {
        // Given
        String recipeId = "999";
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.error(new RuntimeException("Recipe not found")));
        when(recipeService.getIngredientCountForRecipe(recipeId)).thenReturn(Mono.just(0L));
        when(recipeService.hasRecipeIngredients(recipeId)).thenReturn(Mono.just(false));

        // When
        Mono<String> result = recipeController.showDeleteConfirmation(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/error")
            .verifyComplete();
    }

    // ===== DELETE RECIPE TESTS =====

    @Test
    void testDeleteRecipeSuccess() {
        // Given
        String recipeId = "1";
        when(recipeService.deleteRecipeById(recipeId)).thenReturn(Mono.empty());

        // When
        Mono<String> result = recipeController.deleteRecipe(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("redirect:/recipes")
            .verifyComplete();

        verify(recipeService).deleteRecipeById(recipeId);
    }

    @Test
    void testDeleteRecipeError() {
        // Given
        String recipeId = "1";
        when(recipeService.deleteRecipeById(recipeId))
            .thenReturn(Mono.error(new RuntimeException("Delete failed")));

        // When
        Mono<String> result = recipeController.deleteRecipe(recipeId, model);

        // Then
        StepVerifier.create(result)
            .expectNext("recipes/error")
            .verifyComplete();
    }

    // ===== RENDER IMAGE TESTS =====

    @Test
    void testRenderRecipeImageSuccess() {
        // Given
        String recipeId = "1";
        byte[] imageData = "test image data".getBytes();
        RecipeCommand recipe = createRecipeCommand(recipeId, "Test Recipe");
        recipe.setImage(imageData);
        
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.just(recipe));

        // When
        Mono<ResponseEntity<byte[]>> result = recipeController.renderRecipeImage(recipeId);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertEquals(MediaType.IMAGE_JPEG, response.getHeaders().getContentType());
                assertArrayEquals(imageData, response.getBody());
            })
            .verifyComplete();
    }

    @Test
    void testRenderRecipeImageNoImage() {
        // Given
        String recipeId = "1";
        RecipeCommand recipe = createRecipeCommand(recipeId, "Test Recipe");
        recipe.setImage(null);
        
        when(recipeService.findRecipeById(recipeId)).thenReturn(Mono.just(recipe));

        // When
        Mono<ResponseEntity<byte[]>> result = recipeController.renderRecipeImage(recipeId);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()))
            .verifyComplete();
    }

    @Test
    void testRenderRecipeImageRecipeNotFound() {
        // Given
        String recipeId = "999";
        when(recipeService.findRecipeById(recipeId))
            .thenReturn(Mono.error(new RuntimeException("Recipe not found")));

        // When
        Mono<ResponseEntity<byte[]>> result = recipeController.renderRecipeImage(recipeId);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()))
            .verifyComplete();
    }

    // ===== HELPER METHODS =====

    private RecipeCommand createRecipeCommand(String id, String title) {
        RecipeCommand recipe = new RecipeCommand();
        recipe.setId(id);
        recipe.setDescription("Test Description");
        recipe.setPrepTime(10);
        recipe.setCookTime(20);
        recipe.setServings(4);
        recipe.setSource("Test Source");
        recipe.setUrl("http://test.com");
        recipe.setDirections("Test Directions");
        recipe.setDifficulty(Difficulty.EASY.toString());
        recipe.setRecipeIngredients(new ArrayList<>());
        recipe.setCategories(new HashSet<>());
        return recipe;
    }
}