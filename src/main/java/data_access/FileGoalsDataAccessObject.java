package data_access;

import entity.MealEntry;
import entity.NutritionGoals;
import entity.NutritionInfo;
import org.json.JSONObject;
import use_case.food_tracker.FoodTrackerDataAccessInterface;
import use_case.nutritional_goals_monitor.NutritionalGoalsMonitorDataAccessInterface;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

/** Class for JSON data file persistence of nutritional goals and remaining leftover. */
public class FileGoalsDataAccessObject implements NutritionalGoalsMonitorDataAccessInterface {
  private final Path goalsFilePath;
  private final FoodTrackerDataAccessInterface foodTrackerDataAccess;

  /**
   * Construct FileGoalsDataAccessObject.
   *
   * @param foodTrackerDataAccess has the foods eaten in the day
   * @param goalsFilePath path to put files in
   */
  public FileGoalsDataAccessObject(
      String goalsFilePath, FoodTrackerDataAccessInterface foodTrackerDataAccess) {
    this.goalsFilePath = Paths.get(goalsFilePath);
    this.foodTrackerDataAccess = foodTrackerDataAccess;
  }

  @Override
  public void saveGoals(String username, NutritionGoals goals) {
    try {
      if (goalsFilePath.getParent() != null) {
        Files.createDirectories(goalsFilePath.getParent());
      }
      JSONObject root = readRootObject();
      NutritionInfo consumed = getTodayConsumed(username);

      JSONObject userGoals = new JSONObject();
      userGoals.put("calories", goals.getTargetCalories());
      userGoals.put("protein", goals.getTargetProtein());
      userGoals.put("carbs", goals.getTargetCarbs());
      userGoals.put("fat", goals.getTargetFat());

      JSONObject remaining = new JSONObject();
      remaining.put("calories", goals.getTargetCalories() - consumed.getCalories());
      remaining.put("protein", goals.getTargetProtein() - consumed.getProtein());
      remaining.put("carbs", goals.getTargetCarbs() - consumed.getCarbs());
      remaining.put("fat", goals.getTargetFat() - consumed.getFat());

      userGoals.put("remaining", remaining);
      root.put(username, userGoals);
      Files.writeString(goalsFilePath, root.toString(2));
    } catch (IOException e) {
      throw new RuntimeException("Failed to save nutritional goals to JSON", e);
    }
  }

  @Override
  public NutritionGoals getGoals(String username) {
    JSONObject root = readRootObject();
    if (!root.has(username)) {
      return new NutritionGoals(2000, 150, 200, 65);
    }
    JSONObject userGoals = root.getJSONObject(username);
    return new NutritionGoals(
        userGoals.getDouble("calories"),
        userGoals.getDouble("protein"),
        userGoals.getDouble("carbs"),
        userGoals.getDouble("fat"));
  }

  @Override
  public NutritionInfo getTodayConsumed(String username) {
    if (foodTrackerDataAccess == null) {
      return new NutritionInfo(0, 0, 0, 0);
    }
    List<MealEntry> todayEntries = foodTrackerDataAccess.getFoodEntries(username, LocalDate.now());
    double calories = 0;
    double protein = 0;
    double carbs = 0;
    double fat = 0;

    for (MealEntry entry : todayEntries) {
      NutritionInfo info = entry.getNutritionInfo();
      calories += info.getCalories();
      protein += info.getProtein();
      carbs += info.getCarbs();
      fat += info.getFat();
    }
    return new NutritionInfo(calories, protein, carbs, fat);
  }

  private JSONObject readRootObject() {
    try {
      if (!Files.exists(goalsFilePath)) {
        return new JSONObject();
      }
      String content = Files.readString(goalsFilePath).trim();
      return content.isEmpty() ? new JSONObject() : new JSONObject(content);
    } catch (IOException e) {
      throw new RuntimeException("Failed to read nutritional goals JSON", e);
    }
  }
}
