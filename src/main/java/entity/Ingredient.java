package entity;

/**
 * Represents an ingredient that can be added to a recipe.
 */
public class Ingredient {

    private final int fdcId;
    private final String name;
    private final NutritionInfo nutritionPer100g;

    /**
     * Creates a new Ingredient object
     * @param fdcId of the ingredient
     * @param name of the ingredient
     * @param nutritionPer100g of the ingredient
     */
    public Ingredient(int fdcId, String name, NutritionInfo nutritionPer100g) {

        if (fdcId <= 0) {
            throw new IllegalArgumentException("Food ID must be positive.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Ingredient name cannot be empty.");
        }
        if (nutritionPer100g == null) {
            throw new IllegalArgumentException("Nutrition information cannot be null.");
        }

        this.fdcId = fdcId;
        this.name = name;
        this.nutritionPer100g = nutritionPer100g;
    }

    public int getFdcId() {
        return fdcId;
    }
    public String getName() {
        return name;
    }
    public NutritionInfo getNutritionPer100g() {
        return nutritionPer100g;
    }
}
