package com.szamraj.recipe_app_mongodb_reactive.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.szamraj.recipe_app_mongodb_reactive.model.UnitOfMeasure;

import reactor.core.publisher.Mono;

public interface UnitOfMeasureRepository extends ReactiveMongoRepository<UnitOfMeasure, String> {
	public Mono<UnitOfMeasure> findByDescription(String description);
}
