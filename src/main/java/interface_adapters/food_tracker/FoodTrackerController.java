package interface_adapters.food_tracker;

import entity.MealType;
import entity.NutritionInfo;
import use_case.food_tracker.FoodTrackerInputBoundary;
import use_case.food_tracker.FoodTrackerInputData;
// CHECKSTYLE.OFF: ImportOrder
import java.time.LocalDate;

/** Controller for the Food Tracker use case. */
public class FoodTrackerController {

  private final FoodTrackerInputBoundary interactor;

  /**
   * Construct a Controller for the Food Tracker use case.
   *
   * @param interactor takes in FoodTrackerInputBoundary
   */
  public FoodTrackerController(FoodTrackerInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** execute Controller actions for Food Tracker use case. */
  public void execute(
      String username,
      String foodName,
      MealType mealType,
      double quantity,
      String unit,
      NutritionInfo nutritionPerUnit,
      LocalDate date) {

    FoodTrackerInputData inputData =
        new FoodTrackerInputData(
            username, foodName, mealType, quantity, unit, nutritionPerUnit, date);

    interactor.execute(inputData);
  }

  /**
   * Loads the daily log of food eaten.
   *
   * @param username username
   * @param date the date of the daily log
   */
  public void loadDailyLog(String username, LocalDate date) {
    interactor.loadDailyLog(username, date);
  }
}
