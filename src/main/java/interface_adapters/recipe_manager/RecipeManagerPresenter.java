package interface_adapters.recipe_manager;

import use_case.recipe_manager.RecipeManagerOutputBoundary;
import use_case.recipe_manager.RecipeManagerOutputData;

/** Presents the results of recipe-management operations. */
public class RecipeManagerPresenter implements RecipeManagerOutputBoundary {

  private final RecipeManagerViewModel viewModel;

  /**
   * Creates a new RecipeManagerPresenter.
   *
   * @param viewModel the ViewModel to update
   */
  public RecipeManagerPresenter(RecipeManagerViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Updates the ViewModel with the results of a recipe operation.
   *
   * @param outputData the output data from the Interactor
   */
  @Override
  public void present(RecipeManagerOutputData outputData) {

    RecipeManagerState state = new RecipeManagerState();

    state.setMessage(outputData.getMessage());
    state.setRecipe(outputData.getRecipe());
    state.setNutritionInfo(outputData.getNutritionInfo());

    if (outputData.getRecipes() != null) {
      state.setRecipes(outputData.getRecipes());
    } else {
      state.setRecipes(viewModel.getState().getRecipes());
    }

    viewModel.setState(state);
  }
}
