package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.IngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Ingredient;

@Component
public class IngredientCommandToIngredient {

    public Ingredient convert(IngredientCommand ingredientCommand) {
        if (ingredientCommand == null) {
            return null;
        }

        Ingredient ingredient = new Ingredient();
        // Only set ID if it exists (editing). For new, leave null to let MongoDB generate it
        if (ingredientCommand.getId() != null && !ingredientCommand.getId().isEmpty()) {
            ingredient.setId(ingredientCommand.getId());
        }
        ingredient.setDescription(ingredientCommand.getDescription());
        return ingredient;
    }
}