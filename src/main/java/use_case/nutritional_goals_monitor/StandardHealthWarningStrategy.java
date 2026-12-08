package use_case.nutritional_goals_monitor;

import entity.NutritionGoals;

/**
 * Default strategy enforcing standard minimum safe calorie (1200 kcal) and protein (30g)
 * thresholds.
 */
public class StandardHealthWarningStrategy implements GoalWarningStrategy {
  private static final double MIN_SAFE_CALORIES = 1200.0;
  private static final double MIN_SAFE_PROTEIN = 30.0;

  @Override
  public String evaluateWarning(NutritionGoals goals) {
    if (goals.getTargetCalories() >= 0 && goals.getTargetCalories() < MIN_SAFE_CALORIES) {
      return "Warning: Daily calorie target is below 1,200 kcal.";
    }
    if (goals.getTargetProtein() >= 0 && goals.getTargetProtein() < MIN_SAFE_PROTEIN) {
      return "Warning: Daily protein target is below 30g.";
    }
    return null;
  }
}
