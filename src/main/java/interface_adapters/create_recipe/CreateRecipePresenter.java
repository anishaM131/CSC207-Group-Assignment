package interface_adapters.create_recipe;

// CHECKSTYLE.OFF: ImportOrder
import entity.Ingredient;
import entity.NutritionInfo;
import use_case.create_recipe.CreateRecipeOutputBoundary;
import use_case.create_recipe.CreateRecipeOutputData;
import java.util.List;

/** Presenter for the Create Recipe use case. */
public class CreateRecipePresenter implements CreateRecipeOutputBoundary {

  private final CreateRecipeViewModel viewModel;

  /** Construct a Presenter for the Create Recipe use case. */
  public CreateRecipePresenter(CreateRecipeViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Prepares the view after a recipe has been successfully created.
   *
   * @param outputData the output data containing the completed recipe
   */
  @Override
  public void prepareSuccessView(CreateRecipeOutputData outputData) {

    // Retrieve the current state.
    CreateRecipeState state = viewModel.getState();

    // Store the completed recipe and its nutritional information.
    state.setCreatedRecipe(outputData.getRecipe());
    state.setTotalNutrition(outputData.getTotalNutrition());
    state.setNutritionPerServing(outputData.getNutritionPerServing());

    // Clear any previous error.
    state.setError(null);

    // Notify the view of the updated state.
    viewModel.firePropertyChanged();
  }

  /**
   * Prepares the view after an operation fails.
   *
   * @param errorMessage the error message to display
   */
  @Override
  public void prepareFailView(String errorMessage) {

    // Retrieve the current state.
    CreateRecipeState state = viewModel.getState();

    // Store the error message.
    state.setError(errorMessage);

    // Notify the view of the updated state.
    viewModel.firePropertyChanged();
  }

  /**
   * Prepares the view with the results of a food search.
   *
   * @param foods the matching ingredients
   */
  @Override
  public void prepareFoodSearchView(List<Ingredient> foods) {

    // Retrieve the current state.
    CreateRecipeState state = viewModel.getState();

    // Store the search results and clear the previous selection.
    state.setSearchResults(foods);
    state.setSelectedFood(null);

    // Clear any previous error.
    state.setError(null);

    // Notify the view of the updated state.
    viewModel.firePropertyChanged();
  }

  /**
   * Prepares the view with the selected food.
   *
   * @param ingredient the selected ingredient
   */
  @Override
  public void prepareSelectedFoodView(Ingredient ingredient) {

    // Retrieve the current state.
    CreateRecipeState state = viewModel.getState();

    // Store the selected food.
    state.setSelectedFood(ingredient);

    // Clear any previous error.
    state.setError(null);

    // Notify the view of the updated state.
    viewModel.firePropertyChanged();
  }

  /**
   * Prepares the view with a nutrition preview for an unsaved recipe.
   *
   * @param totalNutrition nutrition for the whole recipe
   * @param nutritionPerServing nutrition for one serving
   */
  @Override
  public void prepareNutritionPreviewView(
      NutritionInfo totalNutrition, NutritionInfo nutritionPerServing) {

    // Retrieve the current state.
    CreateRecipeState state = viewModel.getState();

    // Store the calculated nutritional information.
    state.setTotalNutrition(totalNutrition);
    state.setNutritionPerServing(nutritionPerServing);

    // Clear any previous error.
    state.setError(null);

    // Notify the view of the updated state.
    viewModel.firePropertyChanged();
  }
}
