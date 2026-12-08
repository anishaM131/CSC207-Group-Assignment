package use_case.food_tracker;

import entity.MealType;
import entity.NutritionInfo;
import java.time.LocalDate;

/** Stores the information required to log a food item. */
public class FoodTrackerInputData {

  private final String username;
  private final String foodName;
  private final MealType mealType;
  private final double quantity;
  private final String unit;
  private final NutritionInfo nutritionPerUnit;
  private final LocalDate date;

  /**
   * The input data for the food tracker use case.
   *
   * @param username the username of the user
   * @param quantity the quantity
   * @param date the date
   * @param foodName the name of the food
   * @param mealType the type of meal
   * @param unit the serving
   * @param nutritionPerUnit the amount of nutrition per serving
   */
  public FoodTrackerInputData(
      String username,
      String foodName,
      MealType mealType,
      double quantity,
      String unit,
      NutritionInfo nutritionPerUnit,
      LocalDate date) {
    this.username = username;
    this.foodName = foodName;
    this.mealType = mealType;
    this.quantity = quantity;
    this.unit = unit;
    this.nutritionPerUnit = nutritionPerUnit;
    this.date = date;
  }

  public String getUsername() {
    return username;
  }

  public String getFoodName() {
    return foodName;
  }

  public MealType getMealType() {
    return mealType;
  }

  public double getQuantity() {
    return quantity;
  }

  public String getUnit() {
    return unit;
  }

  public NutritionInfo getNutritionPerUnit() {
    return nutritionPerUnit;
  }

  public LocalDate getDate() {
    return date;
  }
}
