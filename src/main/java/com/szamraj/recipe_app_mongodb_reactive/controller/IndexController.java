package com.szamraj.recipe_app_mongodb_reactive.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.thymeleaf.spring6.context.webflux.ReactiveDataDriverContextVariable;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.service.RecipeService;

import reactor.core.publisher.Flux;

@Controller
public class IndexController {
	
	RecipeService recipeService;
	
	public IndexController(RecipeService recipeService) {
		this.recipeService = recipeService;
	}
	
    // === List Recipes (Reactive streaming) ===
    @GetMapping({"", "/", "/list", "/index"})
    public String index(Model model) {
        Flux<RecipeCommand> recipes = recipeService.getAllRecipes();
        model.addAttribute("recipes", new ReactiveDataDriverContextVariable(recipes, 1));
        return "recipes/list";
    }
}
