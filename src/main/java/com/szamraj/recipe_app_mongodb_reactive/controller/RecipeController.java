package com.szamraj.recipe_app_mongodb_reactive.controller;

import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.thymeleaf.spring6.context.webflux.ReactiveDataDriverContextVariable;

import com.szamraj.recipe_app_mongodb_reactive.command.*;
import com.szamraj.recipe_app_mongodb_reactive.model.Difficulty;
import com.szamraj.recipe_app_mongodb_reactive.service.*;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;

@Slf4j
@Controller
@RequestMapping("/recipes")
public class RecipeController {

    private final RecipeService recipeService;
    private final IngredientService ingredientService;
    private final UnitOfMeasureService unitOfMeasureService;
    private final CategoryService categoryService;

    public RecipeController(RecipeService recipeService,
                            IngredientService ingredientService,
                            UnitOfMeasureService unitOfMeasureService,
                            CategoryService categoryService) {
        this.recipeService = recipeService;
        this.ingredientService = ingredientService;
        this.unitOfMeasureService = unitOfMeasureService;
        this.categoryService = categoryService;
    }

    // === List Recipes (Reactive streaming) ===
    @GetMapping({"", "/", "/list"})
    public String listRecipes(Model model) {
        Flux<RecipeCommand> recipes = recipeService.getAllRecipes();
        model.addAttribute("recipes", new ReactiveDataDriverContextVariable(recipes, 1));
        return "recipes/list";
    }

    // === Show Recipe Detail ===
    @GetMapping("/{id}")
    public Mono<String> showRecipe(@PathVariable String id, Model model) {
        return Mono.zip(
                recipeService.findRecipeById(id),
                recipeService.getIngredientCountForRecipe(id)
        ).map(tuple -> {
            RecipeCommand recipe = tuple.getT1();
            Long ingredientCount = tuple.getT2();
            model.addAttribute("recipe", recipe);
            model.addAttribute("ingredientCount", ingredientCount);
            return "recipes/detail";
        }).onErrorResume(ex -> {
            model.addAttribute("errorMessage", ex.getMessage());
            return Mono.just("recipes/error");
        });
    }

    // === Create Recipe Form ===
    @GetMapping({"/new", "/create"})
    public Mono<String> showCreateForm(Model model) {
        RecipeCommand recipeCommand = new RecipeCommand();
        RecipeIngredientCommand emptyIngredient = new RecipeIngredientCommand();
        emptyIngredient.setAmount(BigDecimal.ZERO);
        recipeCommand.getRecipeIngredients().add(emptyIngredient);

        model.addAttribute("recipe", recipeCommand);
        model.addAttribute("action", "Create");

        return addFormAttributes(model).then(Mono.just("recipes/form"));
    }

    // === Edit Recipe Form ===
    @GetMapping("/{id}/edit")
    public Mono<String> showEditForm(@PathVariable String id, Model model) {
        return recipeService.findRecipeById(id)
                .flatMap(recipe -> {
                    if (recipe.getRecipeIngredients().isEmpty()) {
                        RecipeIngredientCommand emptyIngredient = new RecipeIngredientCommand();
                        emptyIngredient.setAmount(BigDecimal.ZERO);
                        recipe.getRecipeIngredients().add(emptyIngredient);
                    }
                    model.addAttribute("recipe", recipe);
                    model.addAttribute("action", "Edit");
                    return addFormAttributes(model).then(Mono.just("recipes/form"));
                })
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("recipes/error");
                });
    }

    // === Save Recipe ===
    @PostMapping
    public Mono<String> saveRecipe(@ModelAttribute("recipe") RecipeCommand recipeCommand,
                                   BindingResult bindingResult,
                                   @RequestPart(value = "imageFile", required = false) FilePart imageFile,
                                   Model model) {
        
        log.info("Received imageFile: {}, filename: {}", 
                 imageFile != null, 
                 imageFile != null ? imageFile.filename() : "null");

        // Remove empty ingredients
        recipeCommand.getRecipeIngredients().removeIf(ri ->
            ri.getIngredientId() == null || ri.getUnitOfMeasureId() == null ||
            ri.getAmount() == null || ri.getAmount().compareTo(BigDecimal.ZERO) <= 0
        );

        if (bindingResult.hasErrors()) {
            model.addAttribute("action", recipeCommand.getId() != null ? "Edit" : "Create");
            return addFormAttributes(model).then(Mono.just("recipes/form"));
        }

        // Handle image processing
        Mono<RecipeCommand> processedRecipeMono;
        
        if (imageFile != null && !imageFile.filename().isEmpty()) {
            // Process new image upload
            processedRecipeMono = DataBufferUtils.join(imageFile.content())
                    .map(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);
                        return bytes;
                    })
                    .doOnNext(bytes -> {
                        log.info("Processed image: {} bytes", bytes.length);
                        recipeCommand.setImage(bytes);
                    })
                    .then(Mono.just(recipeCommand))
                    .onErrorResume(ex -> {
                        log.error("Error processing image: ", ex);
                        return Mono.just(recipeCommand);
                    });
        } else if (recipeCommand.getId() != null) {
            // Editing existing recipe - preserve existing image if no new one uploaded
            processedRecipeMono = recipeService.findRecipeById(recipeCommand.getId())
                    .map(existing -> {
                        if (recipeCommand.getImage() == null || recipeCommand.getImage().length == 0) {
                            recipeCommand.setImage(existing.getImage());
                        }
                        return recipeCommand;
                    })
                    .onErrorReturn(recipeCommand);
        } else {
            // New recipe, no image
            processedRecipeMono = Mono.just(recipeCommand);
        }

        return processedRecipeMono
                .flatMap(recipeService::saveRecipe)
                .map(saved -> "redirect:/recipes/" + saved.getId())
                .onErrorResume(ex -> {
                    log.error("Error saving recipe: ", ex);
                    model.addAttribute("recipe", recipeCommand);
                    model.addAttribute("action", recipeCommand.getId() != null ? "Edit" : "Create");
                    model.addAttribute("errorMessage", "Error saving recipe: " + ex.getMessage());
                    return addFormAttributes(model).then(Mono.just("recipes/form"));
                });
    }
    
    // === Delete Confirmation ===
    @GetMapping("/{id}/delete")
    public Mono<String> showDeleteConfirmation(@PathVariable String id, Model model) {
        return Mono.zip(
                recipeService.findRecipeById(id),
                recipeService.getIngredientCountForRecipe(id),
                recipeService.hasRecipeIngredients(id)
        ).map(tuple -> {
            RecipeCommand recipe = tuple.getT1();
            Long ingredientCount = tuple.getT2();
            Boolean hasIngredients = tuple.getT3();

            model.addAttribute("recipe", recipe);
            model.addAttribute("ingredientCount", ingredientCount);
            model.addAttribute("canDelete", !hasIngredients && ingredientCount == 0);
            return "recipes/delete";
        }).onErrorResume(ex -> {
            model.addAttribute("errorMessage", ex.getMessage());
            return Mono.just("recipes/error");
        });
    }

    // === Delete Recipe ===
    @PostMapping("/{id}/delete")
    public Mono<String> deleteRecipe(@PathVariable String id, Model model) {
        return recipeService.deleteRecipeById(id)
                .then(Mono.just("redirect:/recipes"))
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", "Error deleting recipe: " + ex.getMessage());
                    return Mono.just("recipes/error");
                });
    }

    // === Render Recipe Image ===
    @GetMapping("/{id}/image")
    public Mono<ResponseEntity<byte[]>> renderRecipeImage(@PathVariable String id) {
        log.info("Fetching image for recipe id: {}", id);

        return recipeService.findRecipeById(id)
            .map(recipe -> {
                if (recipe.getImage() == null || recipe.getImage().length == 0) {
                    log.warn("Recipe {} has no image", id);
                    return new ResponseEntity<byte[]>(HttpStatus.NOT_FOUND);
                }

                log.info("Recipe {} has image of {} bytes", id, recipe.getImage().length);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.IMAGE_JPEG);
                headers.setContentLength(recipe.getImage().length);
                return new ResponseEntity<>(recipe.getImage(), headers, HttpStatus.OK);
            })
            .onErrorReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // === Helper to add form attributes (Reactive) ===
    private Mono<Void> addFormAttributes(Model model) {
        Mono<Void> ingredientsMono = ingredientService.getAllIngredients()
                .collectList()
                .doOnNext(list -> model.addAttribute("availableIngredients", list))
                .then();

        Mono<Void> unitsMono = unitOfMeasureService.getAllUnitsOfMeasure()
                .collectList()
                .doOnNext(list -> model.addAttribute("availableUnitsOfMeasure", list))
                .then();

        Mono<Void> categoriesMono = categoryService.getAllCategories()
                .collectList()
                .doOnNext(list -> model.addAttribute("availableCategories", list))
                .then();

        model.addAttribute("difficulties", Difficulty.values());

        return Mono.when(ingredientsMono, unitsMono, categoriesMono);
    }
}
