package use_case.recipe_manager;

/** Input boundary for the Recipe Manager use case. */
public interface RecipeManagerInputBoundary {
  /**
   * Execute the Recipe Manager use case.
   *
   * @param inputData the input
   */
  void execute(RecipeManagerInputData inputData);
}
