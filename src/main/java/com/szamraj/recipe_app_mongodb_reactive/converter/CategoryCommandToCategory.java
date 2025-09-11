package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.CategoryCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Category;

@Component
public class CategoryCommandToCategory {

    public Category convert(CategoryCommand categoryCommand) {
        if (categoryCommand == null) {
            return null;
        }

        Category category = new Category();
        // Only set ID if it exists (editing). For new, leave null to let MongoDB generate it
        if (categoryCommand.getId() != null && !categoryCommand.getId().isEmpty()) {
        	category.setId(categoryCommand.getId());
        }
        category.setDescription(categoryCommand.getDescription());
        return category;
    }
}