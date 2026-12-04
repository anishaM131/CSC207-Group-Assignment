package entity;

/**
 * Represents an ingredient and the quantity used in a recipe.
 */
public class RecipeIngredient {

    private final Ingredient ingredient;
    private final double quantity;
    private final String unit;

    public RecipeIngredient(Ingredient ingredient, double quantity, String unit) {

        if (ingredient == null) {
            throw new IllegalArgumentException("Ingredient cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Unit cannot be empty.");
        }

        this.ingredient = ingredient;
        this.quantity = quantity;
        this.unit = unit;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }
    public double getQuantity() {
        return quantity;
    }
    public String getUnit() {
        return unit;
    }
}
