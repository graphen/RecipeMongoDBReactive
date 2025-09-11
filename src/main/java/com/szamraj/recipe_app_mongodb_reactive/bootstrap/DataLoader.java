package com.szamraj.recipe_app_mongodb_reactive.bootstrap;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.szamraj.recipe_app_mongodb_reactive.model.*;
import com.szamraj.recipe_app_mongodb_reactive.repository.*;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class DataLoader implements CommandLineRunner {

    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;
    private final UnitOfMeasureRepository unitOfMeasureRepository;
    private final CategoryRepository categoryRepository;

    public DataLoader(RecipeRepository recipeRepository,
                      IngredientRepository ingredientRepository,
                      UnitOfMeasureRepository unitOfMeasureRepository,
                      CategoryRepository categoryRepository) {
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
        this.unitOfMeasureRepository = unitOfMeasureRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        recipeRepository.count()
            .flatMapMany(count -> {
                if (count > 0) {
                    System.out.println("Data already loaded, skipping.");
                    return Flux.empty();
                }
                System.out.println("Loading data...");
                return loadData();
            })
            .subscribe(recipe -> System.out.println("Saved recipe: " + recipe.getDescription()));
    }

    private Flux<Recipe> loadData() {

        // Save units
        Mono<UnitOfMeasure> tspMono = unitOfMeasureRepository.save(new UnitOfMeasure("Teaspoon"));
        Mono<UnitOfMeasure> tbspMono = unitOfMeasureRepository.save(new UnitOfMeasure("Tablespoon"));
        Mono<UnitOfMeasure> pcMono = unitOfMeasureRepository.save(new UnitOfMeasure("Piece"));

        // Save categories
        Mono<Category> americanMono = categoryRepository.save(new Category("American"));
        Mono<Category> mexicanMono = categoryRepository.save(new Category("Mexican"));

        // Save ingredients
        Flux<Ingredient> ingredientsFlux = Flux.concat(
            ingredientRepository.save(new Ingredient("Avocado")),
            ingredientRepository.save(new Ingredient("Salt")),
            ingredientRepository.save(new Ingredient("Lime Juice")),
            ingredientRepository.save(new Ingredient("Red Onion")),
            ingredientRepository.save(new Ingredient("Garlic")),
            ingredientRepository.save(new Ingredient("Chili")),
            ingredientRepository.save(new Ingredient("Tomato")),
            ingredientRepository.save(new Ingredient("Chicken")),
            ingredientRepository.save(new Ingredient("Paprika"))
        );
        Mono<List<Ingredient>> ingredientsListMono = ingredientsFlux.collectList();

        return Mono.zip(tspMono, tbspMono, pcMono, americanMono, mexicanMono, ingredientsListMono)
            .flatMapMany(tuple -> {
                UnitOfMeasure tsp = tuple.getT1();
                UnitOfMeasure tbsp = tuple.getT2();
                UnitOfMeasure pc = tuple.getT3();
                Category american = tuple.getT4();
                Category mexican = tuple.getT5();
                List<Ingredient> ingredients = tuple.getT6();

                // === Perfect Guacamole ===
                Recipe guac = new Recipe();
                guac.setDescription("Perfect Guacamole");
                guac.setPrepTime(10);
                guac.setCookTime(0);
                guac.setServings(2);
                guac.setSource("Simply Recipes");
                guac.setUrl("https://www.simplyrecipes.com/recipes/perfect_guacamole/");
                guac.setDirections("1 Cut avocado ...\n2 Mash ...\n3 Add rest...");
                guac.setDifficulty(Difficulty.EASY);
                guac.setCategories(Set.of(american, mexican));
                guac.setNotes(new Notes("For best flavor, let it sit for 30 minutes."));

                Ingredient av = ingredients.stream().filter(i -> i.getDescription().equals("Avocado")).findFirst().get();
                Ingredient sl = ingredients.stream().filter(i -> i.getDescription().equals("Salt")).findFirst().get();
                Ingredient lj = ingredients.stream().filter(i -> i.getDescription().equals("Lime Juice")).findFirst().get();
                Ingredient ro = ingredients.stream().filter(i -> i.getDescription().equals("Red Onion")).findFirst().get();
                Ingredient gr = ingredients.stream().filter(i -> i.getDescription().equals("Garlic")).findFirst().get();
                Ingredient ch = ingredients.stream().filter(i -> i.getDescription().equals("Chili")).findFirst().get();
                Ingredient tm = ingredients.stream().filter(i -> i.getDescription().equals("Tomato")).findFirst().get();

                guac.addRecipeIngredient(av, BigDecimal.valueOf(2), pc);
                guac.addRecipeIngredient(sl, BigDecimal.valueOf(0.5), tsp);
                guac.addRecipeIngredient(lj, BigDecimal.valueOf(1), tbsp);
                guac.addRecipeIngredient(ro, BigDecimal.valueOf(2), tbsp);
                guac.addRecipeIngredient(gr, BigDecimal.valueOf(1), pc);
                guac.addRecipeIngredient(ch, BigDecimal.valueOf(1), pc);
                guac.addRecipeIngredient(tm, BigDecimal.valueOf(1), pc);

                // === Spicy Grilled Chicken ===
                Recipe chickenRecipe = new Recipe();
                chickenRecipe.setDescription("Spicy Grilled Chicken");
                chickenRecipe.setPrepTime(15);
                chickenRecipe.setCookTime(20);
                chickenRecipe.setServings(4);
                chickenRecipe.setSource("Spice Masters");
                chickenRecipe.setUrl("https://www.example.com/spicy-grilled-chicken");
                chickenRecipe.setDirections("1 Mix spices ...\n2 Marinate ...\n3 Grill ...");
                chickenRecipe.setDifficulty(Difficulty.MODERATE);
                chickenRecipe.setCategories(Set.of(american));
                chickenRecipe.setNotes(new Notes("Marinate overnight for best results."));

                Ingredient ck = ingredients.stream().filter(i -> i.getDescription().equals("Chicken")).findFirst().get();
                Ingredient pa = ingredients.stream().filter(i -> i.getDescription().equals("Paprika")).findFirst().get();

                chickenRecipe.addRecipeIngredient(ck, BigDecimal.valueOf(1), pc);
                chickenRecipe.addRecipeIngredient(gr, BigDecimal.valueOf(2), pc);
                chickenRecipe.addRecipeIngredient(sl, BigDecimal.valueOf(1), tsp);
                chickenRecipe.addRecipeIngredient(pa, BigDecimal.valueOf(1), tbsp);
                chickenRecipe.addRecipeIngredient(lj, BigDecimal.valueOf(1), tbsp);

                return recipeRepository.saveAll(Flux.just(guac, chickenRecipe));
            });
    }
}

