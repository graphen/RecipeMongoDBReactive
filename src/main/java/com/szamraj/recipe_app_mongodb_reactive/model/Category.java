package com.szamraj.recipe_app_mongodb_reactive.model;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

@Document(collection = "categories")
public class Category {

	@Id
	private String id;
	
	private String description;
	
	public Category() {
		super();
	}

	public Category(String description) {
		super();
		this.description = description;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
