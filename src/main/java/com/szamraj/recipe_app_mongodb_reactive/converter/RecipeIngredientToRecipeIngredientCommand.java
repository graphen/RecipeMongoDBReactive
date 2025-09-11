package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.RecipeIngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.RecipeIngredient;

@Component
public class RecipeIngredientToRecipeIngredientCommand {

    public RecipeIngredientCommand convert(RecipeIngredient ri) {
        if (ri == null) return null;

        RecipeIngredientCommand command = new RecipeIngredientCommand();

        command.setId(ri.getId());
        command.setAmount(ri.getAmount());

        if (ri.getIngredient() != null) {
            command.setIngredientId(ri.getIngredient().getId());
            command.setIngredientDescription(ri.getIngredient().getDescription());
        }

        if (ri.getUnitOfMeasure() != null) {
            command.setUnitOfMeasureId(ri.getUnitOfMeasure().getId());
            command.setUnitOfMeasureDescription(ri.getUnitOfMeasure().getDescription());
        }

        return command;
    }
}
