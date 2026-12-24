package com.pantrynoir.recipe.repository;

import com.pantrynoir.recipe.document.RecipeDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends MongoRepository<RecipeDocument, String> {

    Optional<RecipeDocument> findByMealId(String mealId);

    List<RecipeDocument> findByCategoryIgnoreCase(String category);

    List<RecipeDocument> findByMealNameContainingIgnoreCase(String query);
}
