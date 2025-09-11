package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.UnitOfMeasureCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.UnitOfMeasure;

@Component
public class UnitOfMeasureToUnitOfMeasureCommand {

    public UnitOfMeasureCommand convert(UnitOfMeasure unit) {
        if (unit == null) return null;

        UnitOfMeasureCommand command = new UnitOfMeasureCommand();
        command.setId(unit.getId());
        command.setDescription(unit.getDescription());
        return command;
    }
}
