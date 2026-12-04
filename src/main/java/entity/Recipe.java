package entity;

import java.util.List;

/**
 * Represents a recipe containing ingredients, preparation instructions,
 * and information on serving size and nutritional value.
 */
public class Recipe {

    private final String title;
    private final int servingSize;
    private final String instructions;
    private final List<RecipeIngredient> ingredients;
    private final NutritionInfo totalNutrition;

    public Recipe(String title, int servingSize, String instructions,
                  List<RecipeIngredient> ingredients, NutritionInfo totalNutrition) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Recipe title cannot be empty.");
        }
        if (servingSize <= 0) {
            throw new IllegalArgumentException("Serving size must be positive.");
        }
        if (instructions == null || instructions.isBlank()) {
            throw new IllegalArgumentException("Instructions cannot be empty.");
        }
        if (ingredients == null || ingredients.isEmpty()) {
            throw new IllegalArgumentException("Recipe must contain at least 1 ingredient.");
        }
        if (totalNutrition == null) {
            throw new IllegalArgumentException("Nutritional information cannot be null.");
        }

        this.title = title;
        this.servingSize = servingSize;
        this.instructions = instructions;
        this.ingredients = List.copyOf(ingredients);
        this.totalNutrition = totalNutrition;
    }

    public String getTitle() {
        return title;
    }
    public int getServingSize() {
        return servingSize;
    }
    public String getInstructions() {
        return instructions;
    }
    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }
    public NutritionInfo getTotalNutrition() {
        return totalNutrition;
    }
    public NutritionInfo getNutritionPerServing() {
        return totalNutrition.scale(1.0 / servingSize);
    }
}
