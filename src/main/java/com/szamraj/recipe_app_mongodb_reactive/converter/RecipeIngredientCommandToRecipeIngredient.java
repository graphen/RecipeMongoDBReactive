package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeIngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Ingredient;
import com.szamraj.recipe_app_mongodb_reactive.model.RecipeIngredient;
import com.szamraj.recipe_app_mongodb_reactive.model.UnitOfMeasure;

@Component
public class RecipeIngredientCommandToRecipeIngredient {

    public RecipeIngredient convert(RecipeIngredientCommand command) {
        if (command == null) return null;

        RecipeIngredient ri = new RecipeIngredient();

        // Only set ID if editing
        if (command.getId() != null && !command.getId().isEmpty()) {
            ri.setId(command.getId());
        }

        ri.setAmount(command.getAmount());

        // Create Ingredient object if ingredientId or ingredientDescription exists
        if ((command.getIngredientId() != null && !command.getIngredientId().isEmpty())
                || (command.getIngredientDescription() != null && !command.getIngredientDescription().isEmpty())) {
            Ingredient ingredient = new Ingredient();
            if (command.getIngredientId() != null && !command.getIngredientId().isEmpty()) {
                ingredient.setId(command.getIngredientId());
            }
            ingredient.setDescription(command.getIngredientDescription());
            ri.setIngredient(ingredient);
        }

        // Create UnitOfMeasure object if unitOfMeasureId or description exists
        if ((command.getUnitOfMeasureId() != null && !command.getUnitOfMeasureId().isEmpty())
                || (command.getUnitOfMeasureDescription() != null && !command.getUnitOfMeasureDescription().isEmpty())) {
            UnitOfMeasure uom = new UnitOfMeasure();
            if (command.getUnitOfMeasureId() != null && !command.getUnitOfMeasureId().isEmpty()) {
                uom.setId(command.getUnitOfMeasureId());
            }
            uom.setDescription(command.getUnitOfMeasureDescription());
            ri.setUnitOfMeasure(uom);
        }

        return ri;
    }
}
