package use_case.food_tracker;

import entity.MealEntry;
import entity.NutritionInfo;
import java.time.LocalDate;
import java.util.List;

/** Interactor for the Food Tracker use case. */
public class FoodTrackerInteractor implements FoodTrackerInputBoundary {

  private final FoodTrackerDataAccessInterface dataAccess;
  private final FoodTrackerOutputBoundary presenter;

  /**
   * Construct the Interactor for the Food Tracker use case.
   *
   * @param dataAccess the data access
   * @param presenter the presenter
   */
  public FoodTrackerInteractor(
      FoodTrackerDataAccessInterface dataAccess, FoodTrackerOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute(FoodTrackerInputData inputData) {

    if (inputData.getUsername() == null || inputData.getUsername().trim().isEmpty()) {
      presenter.prepareFailView("Username cannot be empty.");
      return;
    }

    if (inputData.getQuantity() <= 0 || !Double.isFinite(inputData.getQuantity())) {
      presenter.prepareFailView("Quantity must be positive.");
      return;
    }

    if (inputData.getNutritionPerUnit() == null) {
      presenter.prepareFailView("Nutrition information is missing.");
      return;
    }

    NutritionInfo nutrition =
        scaleNutrition(inputData.getNutritionPerUnit(), inputData.getQuantity());

    MealEntry entry;

    try {
      entry =
          new MealEntry(
              inputData.getFoodName(),
              inputData.getMealType(),
              inputData.getQuantity(),
              inputData.getUnit(),
              nutrition,
              inputData.getDate());
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
      return;
    }

    dataAccess.addFoodEntry(inputData.getUsername(), entry);

    loadDailyLog(inputData.getUsername(), inputData.getDate());
  }

  @Override
  public void loadDailyLog(String username, LocalDate date) {

    if (username == null || username.trim().isEmpty() || date == null) {
      presenter.prepareFailView("Invalid user or date.");
      return;
    }

    List<MealEntry> entries = dataAccess.getFoodEntries(username, date);

    NutritionInfo total = new NutritionInfo(0, 0, 0, 0);

    for (MealEntry entry : entries) {
      total = total.add(entry.getNutritionInfo());
    }

    presenter.prepareSuccessView(new FoodTrackerOutputData(entries, total));
  }

  private NutritionInfo scaleNutrition(NutritionInfo nutrition, double quantity) {
    return new NutritionInfo(
        nutrition.getCalories() * quantity,
        nutrition.getProtein() * quantity,
        nutrition.getCarbs() * quantity,
        nutrition.getFat() * quantity);
  }
}
