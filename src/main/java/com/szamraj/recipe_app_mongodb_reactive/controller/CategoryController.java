package com.szamraj.recipe_app_mongodb_reactive.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.spring6.context.webflux.ReactiveDataDriverContextVariable;

import com.szamraj.recipe_app_mongodb_reactive.command.CategoryCommand;
import com.szamraj.recipe_app_mongodb_reactive.service.CategoryService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // === List Categories ===
    @GetMapping({"", "/", "/list"})
    public String listCategories(Model model) {
        Flux<CategoryCommand> categories = categoryService.getAllCategories();
        model.addAttribute("categories", new ReactiveDataDriverContextVariable(categories, 1));
        return "categories/list";
    }

    // === Show Category Details ===
    @GetMapping("/{id}")
    public Mono<String> showCategory(@PathVariable String id, Model model) {
        return categoryService.findCategoryById(id)
                .flatMap(category ->
                        categoryService.getRecipeCountForCategory(id)
                                .map(count -> {
                                    model.addAttribute("category", category);
                                    model.addAttribute("recipeCount", count);
                                    return "categories/detail";
                                })
                )
                .onErrorResume(ex -> {
                    log.error("Error showing category {}", id, ex);
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("categories/error");
                });
    }

    // === Create Form ===
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new CategoryCommand());
        model.addAttribute("action", "Create");
        return "categories/form";
    }

    // === Edit Form ===
    @GetMapping("/{id}/edit")
    public Mono<String> showEditForm(@PathVariable String id, Model model) {
        return categoryService.findCategoryById(id)
                .map(category -> {
                    model.addAttribute("category", category);
                    model.addAttribute("action", "Edit");
                    return "categories/form";
                })
                .onErrorResume(ex -> {
                    log.error("Error editing category {}", id, ex);
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("categories/error");
                });
    }

    // === Save Category ===
    @PostMapping
    public Mono<String> saveCategory(@ModelAttribute("category") CategoryCommand categoryCommand, Model model) {
        return categoryService.saveCategory(categoryCommand)
                .map(saved -> {
                    log.info("Category saved with id: {}", saved.getId());
                    return "redirect:/categories";
                })
                .onErrorResume(ex -> {
                    log.error("Error saving category {}", categoryCommand.getId(), ex);
                    model.addAttribute("category", categoryCommand);
                    model.addAttribute("action", categoryCommand.getId() != null ? "Edit" : "Create");
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("categories/form");
                });
    }

    // === Delete Confirmation ===
    @GetMapping("/{id}/delete")
    public Mono<String> showDeleteConfirmation(@PathVariable String id, Model model) {
        return categoryService.findCategoryById(id)
                .flatMap(category ->
                        categoryService.getRecipeCountForCategory(id)
                                .map(count -> {
                                    model.addAttribute("category", category);
                                    model.addAttribute("recipeCount", count);
                                    model.addAttribute("canDelete", count == 0);
                                    return "categories/delete";
                                })
                )
                .onErrorResume(ex -> {
                    log.error("Error preparing delete confirmation for {}", id, ex);
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("categories/error");
                });
    }

    // === Delete Category ===
    @PostMapping("/{id}/delete")
    public Mono<String> deleteCategory(@PathVariable String id, Model model) {
        return categoryService.findCategoryById(id)
                .flatMap(category ->
                        categoryService.deleteCategoryById(id)
                                .thenReturn(category.getDescription())
                )
                .map(desc -> "redirect:/categories")
                .onErrorResume(ex -> {
                    log.error("Error deleting category {}", id, ex);
                    model.addAttribute("errorMessage", ex.getMessage());
                    return Mono.just("categories/error");
                });
    }
}
