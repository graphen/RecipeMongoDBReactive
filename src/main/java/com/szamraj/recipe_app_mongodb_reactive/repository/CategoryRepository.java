package com.szamraj.recipe_app_mongodb_reactive.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.szamraj.recipe_app_mongodb_reactive.model.Category;

import reactor.core.publisher.Mono;

public interface CategoryRepository extends ReactiveMongoRepository<Category, String> {
	public Mono<Category> findByDescription(String description);
}
