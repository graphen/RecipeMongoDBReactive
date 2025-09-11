package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.UnitOfMeasureCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.UnitOfMeasure;

@Component
public class UnitOfMeasureCommandToUnitOfMeasure {

    public UnitOfMeasure convert(UnitOfMeasureCommand command) {
        if (command == null) return null;

        UnitOfMeasure unit = new UnitOfMeasure();

        // Only set ID if editing (exists). New entity -> leave null for MongoDB to generate
        if (command.getId() != null && !command.getId().isEmpty()) {
            unit.setId(command.getId());
        }

        unit.setDescription(command.getDescription());
        return unit;
    }
}
