package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.CategoryCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Category;

@Component
public class CategoryToCategoryCommand {

    public CategoryCommand convert(Category category) {
        if (category == null) {
            return null;
        }

        CategoryCommand categoryCommand = new CategoryCommand();
        categoryCommand.setId(category.getId());
        categoryCommand.setDescription(category.getDescription());
        return categoryCommand;
    }
}
