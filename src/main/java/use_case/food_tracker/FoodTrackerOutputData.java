package use_case.food_tracker;

import entity.MealEntry;
import entity.NutritionInfo;
import java.util.List;

/** Stores the information returned by the Food Tracker use case. */
public class FoodTrackerOutputData {

  private final List<MealEntry> entries;
  private final NutritionInfo dailyNutrition;

  /**
   * Constructures the Output Data for the Food Tracker use case.
   *
   * @param dailyNutrition the daily nutrition
   * @param entries the entries of the food eaten
   */
  public FoodTrackerOutputData(List<MealEntry> entries, NutritionInfo dailyNutrition) {
    this.entries = entries;
    this.dailyNutrition = dailyNutrition;
  }

  public List<MealEntry> getEntries() {
    return entries;
  }

  public NutritionInfo getDailyNutrition() {
    return dailyNutrition;
  }
}
