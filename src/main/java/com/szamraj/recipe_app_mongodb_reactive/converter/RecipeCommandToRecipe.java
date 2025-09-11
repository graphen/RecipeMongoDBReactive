package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.command.RecipeIngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Category;
import com.szamraj.recipe_app_mongodb_reactive.model.Difficulty;
import com.szamraj.recipe_app_mongodb_reactive.model.Recipe;
import com.szamraj.recipe_app_mongodb_reactive.model.RecipeIngredient;

@Component
public class RecipeCommandToRecipe {

    private final RecipeIngredientCommandToRecipeIngredient recipeIngredientConverter;
    private final NotesCommandToNotes notesConverter;

    public RecipeCommandToRecipe(RecipeIngredientCommandToRecipeIngredient recipeIngredientConverter,
                                 NotesCommandToNotes notesConverter) {
        this.recipeIngredientConverter = recipeIngredientConverter;
        this.notesConverter = notesConverter;
    }

    public Recipe convert(RecipeCommand command) {
        if (command == null) return null;

        Recipe recipe = new Recipe();

        // Set ID only if editing
        if (command.getId() != null && !command.getId().isEmpty()) {
            recipe.setId(command.getId());
        }

        recipe.setDescription(command.getDescription());
        recipe.setCookTime(command.getCookTime());
        recipe.setPrepTime(command.getPrepTime());
        recipe.setServings(command.getServings());
        recipe.setSource(command.getSource());
        recipe.setUrl(command.getUrl());
        recipe.setDirections(command.getDirections());
        recipe.setDifficulty(command.getDifficulty() != null ? Difficulty.valueOf(command.getDifficulty()) : null);
        recipe.setImage(command.getImage());

        // Convert notes
        if (command.getNotes() != null) {
            recipe.setNotes(notesConverter.convert(command.getNotes()));
        }

        // Convert ingredients
        if (command.getRecipeIngredients() != null) {
            for (RecipeIngredientCommand ric : command.getRecipeIngredients()) {
                RecipeIngredient ri = recipeIngredientConverter.convert(ric);
                if (ri != null) recipe.getRecipeIngredients().add(ri);
            }
        }

        // Convert categories
        if (command.getCategories() != null) {
            for (String catId : command.getCategories()) {
                Category c = new Category();
                c.setId(catId);
                recipe.getCategories().add(c);
            }
        }

        return recipe;
    }
}
