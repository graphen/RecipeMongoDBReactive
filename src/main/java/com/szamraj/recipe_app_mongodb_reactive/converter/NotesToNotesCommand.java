package com.szamraj.recipe_app_mongodb_reactive.converter;

import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.command.NotesCommand;
import com.szamraj.recipe_app_mongodb_reactive.model.Notes;

@Component
public class NotesToNotesCommand {

    public NotesCommand convert(Notes notes) {
        if (notes == null) return null;

        NotesCommand notesCommand = new NotesCommand();

        notesCommand.setId(notes.getId());
        notesCommand.setRecipeNotes(notes.getRecipeNotes());

        return notesCommand;
    }
}
