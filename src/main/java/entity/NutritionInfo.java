package entity;
/**
 * An entity that represents the nutritional information
 */

public class NutritionInfo {
  private final double calories;
  private final double protein;
  private final double carbs;
  private final double fat;

  /**
   * Creates a new NutritionInfo object with calories, protein, carbs, and fat information
   * @param calories of the ingredient
   * @param carbs of the ingredient
   * @param fat of the ingredient
   * @param protein of the ingredient
   */
  public NutritionInfo(double calories, double protein, double carbs, double fat) {
    this.calories = calories;
    this.protein = protein;
    this.carbs = carbs;
    this.fat = fat;
  }

  public double getCalories() { return calories; }
  public double getProtein() { return protein; }
  public double getCarbs() { return carbs; }
  public double getFat() { return fat; }

  /**
   * Combine two NutritionInfo objects into a single total
   * @param other NutritionInfo object
   */
  public NutritionInfo add(NutritionInfo other) {
    return new NutritionInfo(
        this.calories + other.calories,
        this.protein + other.protein,
        this.carbs + other.carbs,
        this.fat + other.fat
    );
  }

  /**
   * Returns a new NutritionInfo object scaled by a given factor
   * @param factor of the scale
   */
  public NutritionInfo scale(double factor) {
    return new NutritionInfo(
            this.calories * factor,
            this.protein * factor,
            this.carbs * factor,
            this.fat * factor
    );
  }
}
