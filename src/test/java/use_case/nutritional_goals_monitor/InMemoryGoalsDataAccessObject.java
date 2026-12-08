package use_case.nutritional_goals_monitor;

import entity.NutritionGoals;
import entity.NutritionInfo;
import java.util.HashMap;
import java.util.Map;

/** In memory DAO for the Goals Monitor Use Case. */
public class InMemoryGoalsDataAccessObject implements NutritionalGoalsMonitorDataAccessInterface {
  private final Map<String, NutritionGoals> goalsByUser = new HashMap<>();

  @Override
  public void saveGoals(String username, NutritionGoals goals) {
    goalsByUser.put(username, goals);
  }

  @Override
  public NutritionGoals getGoals(String username) {
    return goalsByUser.getOrDefault(username, new NutritionGoals(2000, 150, 200, 65));
  }

  @Override
  public NutritionInfo getTodayConsumed(String username) {
    // Sample consumed values so you can see progress calculations in the UI
    return new NutritionInfo(1150, 85, 120, 32);
  }
}
