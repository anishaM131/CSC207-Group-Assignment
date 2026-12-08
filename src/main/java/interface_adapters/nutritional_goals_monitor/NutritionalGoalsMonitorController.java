package interface_adapters.nutritional_goals_monitor;

// CHECKSTYLE.OFF: AvoidStarImport
import use_case.nutritional_goals_monitor.*;

/** Controller for the Nutritional Goals Monitor Use Case. */
public class NutritionalGoalsMonitorController {
  private final NutritionalGoalsMonitorInputBoundary interactor;

  /**
   * Construct a Controller for the Nutritional Goals Monitor Use Case.
   *
   * @param interactor for the Nutritional goals monitor use case
   */
  public NutritionalGoalsMonitorController(NutritionalGoalsMonitorInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Executes the Nutritional Goals Monitor Use Case to save updated targets.
   *
   * @param username the active user's username
   * @param caloriesText the target daily calories entered by the user
   * @param proteinText the target daily protein (g) entered by the user
   * @param carbsText the target daily carbohydrates (g) entered by the user
   * @param fatText the target daily fat (g) entered by the user
   * @param mode the selected dietary goal mode ("Standard Health" or "High-Protein")
   */
  public void execute(
      String username,
      String caloriesText,
      String proteinText,
      String carbsText,
      String fatText,
      String mode) {
    try {
      double calories = Double.parseDouble(caloriesText.trim());
      double protein = Double.parseDouble(proteinText.trim());
      double carbs = Double.parseDouble(carbsText.trim());
      double fat = Double.parseDouble(fatText.trim());

      GoalWarningStrategy strategy;
      if ("High-Protein".equals(mode)) {
        strategy = new HighProteinWarningStrategy();
      } else if ("Low-Carb / Keto".equals(mode)) {
        strategy = new LowCarbWarningStrategy();
      } else {
        strategy = new StandardHealthWarningStrategy();
      }
      if ("High-Protein + Keto".equals(mode)) {
        strategy =
            new CombinedWarningDecorator(
                new HighProteinWarningStrategy(), new LowCarbWarningStrategy());
      }

      NutritionalGoalsMonitorInputData inputData =
          new NutritionalGoalsMonitorInputData(username, calories, protein, carbs, fat, strategy);
      interactor.execute(inputData);
    } catch (NumberFormatException e) {
      // trigger the Interactor's invalid-input fail view
      interactor.execute(
          new NutritionalGoalsMonitorInputData(
              username, -1, 0, 0, 0, new StandardHealthWarningStrategy()));
    }
  }

  /**
   * Connects to current progress.
   *
   * @param username of the user
   */
  public void loadProgress(String username) {
    interactor.loadProgress(username);
  }
}
