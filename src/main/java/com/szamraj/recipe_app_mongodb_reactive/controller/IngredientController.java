package com.szamraj.recipe_app_mongodb_reactive.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.spring6.context.webflux.ReactiveDataDriverContextVariable;

import com.szamraj.recipe_app_mongodb_reactive.command.IngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.service.IngredientService;

import reactor.core.publisher.Mono;

@Slf4j
@Controller
@RequestMapping("/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    // === List Ingredients ===
    @GetMapping({"", "/", "/list"})
    public String listIngredients(Model model) {
        model.addAttribute("ingredients",
                new ReactiveDataDriverContextVariable(ingredientService.getAllIngredients(), 1));
        return "ingredients/list";
    }

    // === Show Ingredient Details ===
    @GetMapping("/{id}")
    public Mono<String> showIngredient(@PathVariable String id, Model model) {
        return ingredientService.findIngredientById(id)
                .flatMap(ingredient ->
                        ingredientService.getRecipeCountForIngredient(id)
                                .map(count -> {
                                    model.addAttribute("ingredient", ingredient);
                                    model.addAttribute("recipeCount", count);
                                    return "ingredients/detail";
                                })
                )
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("ingredients/error");
                });
    }

    // === Create Form ===
    @GetMapping({"/new", "/create"})
    public String showCreateForm(Model model) {
        model.addAttribute("ingredient", new IngredientCommand());
        model.addAttribute("action", "Create");
        return "ingredients/form";
    }

    // === Edit Form ===
    @GetMapping("/{id}/edit")
    public Mono<String> showEditForm(@PathVariable String id, Model model) {
        return ingredientService.findIngredientById(id)
                .map(ingredient -> {
                    model.addAttribute("ingredient", ingredient);
                    model.addAttribute("action", "Edit");
                    return "ingredients/form";
                })
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("ingredients/error");
                });
    }

    // === Save Ingredient ===
    @PostMapping
    public Mono<String> saveIngredient(@ModelAttribute("ingredient") IngredientCommand ingredientCommand, Model model) {
        return ingredientService.saveIngredient(ingredientCommand)
                .map(saved -> {
                    // Redirect to the detail page of the saved ingredient
                    return "redirect:/ingredients/" + saved.getId();
                })
                .onErrorResume(ex -> {
                    model.addAttribute("ingredient", ingredientCommand);
                    model.addAttribute("action", ingredientCommand.getId() != null ? "Edit" : "Create");
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("ingredients/form");
                });
    }

    // === Delete Confirmation ===
    @GetMapping("/{id}/delete")
    public Mono<String> showDeleteConfirmation(@PathVariable String id, Model model) {
        return ingredientService.findIngredientById(id)
                .flatMap(ingredient ->
                        ingredientService.getRecipeCountForIngredient(id)
                                .map(count -> {
                                    model.addAttribute("ingredient", ingredient);
                                    model.addAttribute("recipeCount", count);
                                    model.addAttribute("canDelete", count == 0);
                                    return "ingredients/delete";
                                })
                )
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("ingredients/error");
                });
    }

    // === Delete Ingredient ===
    @PostMapping("/{id}/delete")
    public Mono<String> deleteIngredient(@PathVariable String id, Model model) {
        return ingredientService.findIngredientById(id)
                .flatMap(ingredient ->
                        ingredientService.deleteIngredientById(id)
                                .thenReturn(ingredient.getDescription())
                )
                .map(desc -> "redirect:/ingredients")
                .onErrorResume(ex -> {
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("ingredients/error");
                });
    }
}
