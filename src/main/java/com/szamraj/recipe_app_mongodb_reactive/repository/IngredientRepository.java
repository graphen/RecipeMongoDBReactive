package com.szamraj.recipe_app_mongodb_reactive.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.szamraj.recipe_app_mongodb_reactive.model.Ingredient;

public interface IngredientRepository extends ReactiveMongoRepository<Ingredient, String> {

}
