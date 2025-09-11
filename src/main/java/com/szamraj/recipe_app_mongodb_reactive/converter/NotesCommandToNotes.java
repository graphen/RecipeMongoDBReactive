package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.NotesCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Notes;

@Component
public class NotesCommandToNotes {

    public Notes convert(NotesCommand notesCommand) {
        if (notesCommand == null) return null;

        Notes notes = new Notes();

        // Only set ID if it exists
        if (notesCommand.getId() != null && !notesCommand.getId().isEmpty()) {
            notes.setId(notesCommand.getId());
        }

        notes.setRecipeNotes(notesCommand.getRecipeNotes());
        return notes;
    }
}
