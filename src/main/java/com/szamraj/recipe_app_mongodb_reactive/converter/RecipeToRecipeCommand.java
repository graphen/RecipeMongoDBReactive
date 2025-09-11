package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.NotesCommand;
import com.szamraj.recipe_app_mongodb_reactive.command.RecipeCommand;
import com.szamraj.recipe_app_mongodb_reactive.command.RecipeIngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Category;
import com.szamraj.recipe_app_mongodb_reactive.model.Recipe;
import com.szamraj.recipe_app_mongodb_reactive.model.RecipeIngredient;

@Component
public class RecipeToRecipeCommand {

    private final RecipeIngredientToRecipeIngredientCommand recipeIngredientConverter;
    private final NotesToNotesCommand notesConverter;

    public RecipeToRecipeCommand(RecipeIngredientToRecipeIngredientCommand recipeIngredientConverter,
                                 NotesToNotesCommand notesConverter) {
        this.recipeIngredientConverter = recipeIngredientConverter;
        this.notesConverter = notesConverter;
    }

    public RecipeCommand convert(Recipe recipe) {
        if (recipe == null) return null;

        RecipeCommand command = new RecipeCommand();

        command.setId(recipe.getId());
        command.setDescription(recipe.getDescription());
        command.setCookTime(recipe.getCookTime());
        command.setPrepTime(recipe.getPrepTime());
        command.setServings(recipe.getServings());
        command.setSource(recipe.getSource());
        command.setUrl(recipe.getUrl());
        command.setDirections(recipe.getDirections());
        command.setDifficulty(recipe.getDifficulty() != null ? recipe.getDifficulty().name() : null);
        command.setImage(recipe.getImage());

        // Convert notes
        if (recipe.getNotes() != null) {
            NotesCommand notesCommand = notesConverter.convert(recipe.getNotes());
            command.setNotes(notesCommand);
        }

        // Convert ingredients
        if (recipe.getRecipeIngredients() != null) {
            for (RecipeIngredient ri : recipe.getRecipeIngredients()) {
                RecipeIngredientCommand ric = recipeIngredientConverter.convert(ri);
                if (ric != null) command.getRecipeIngredients().add(ric);
            }
        }

        // Convert categories to IDs
        if (recipe.getCategories() != null) {
            for (Category c : recipe.getCategories()) {
                if (c.getId() != null) command.getCategories().add(c.getId());
            }
        }

        return command;
    }
}
