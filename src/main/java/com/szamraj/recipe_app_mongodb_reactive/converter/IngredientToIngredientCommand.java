package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.IngredientCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Ingredient;

@Component
public class IngredientToIngredientCommand {

    public IngredientCommand convert(Ingredient ingredient) {
        if (ingredient == null) { 
        	return null;
        }

        IngredientCommand command = new IngredientCommand();
        command.setId(ingredient.getId());
        command.setDescription(ingredient.getDescription());
        return command;
    }
}