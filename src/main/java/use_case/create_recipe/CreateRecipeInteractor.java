package use_case.create_recipe;

// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.Ingredient;
import entity.NutritionInfo;
import java.util.List;

/** Interactor for the Create Recipe use case. */
public class CreateRecipeInteractor implements CreateRecipeInputBoundary {

  private final RecipeDataAccessInterface recipeDataAccess;
  private final FoodDataAccessInterface foodDataAccess;
  private final CreateRecipeOutputBoundary presenter;

  /**
   * Creates a new CreateRecipeInteractor.
   *
   * @param recipeDataAccess the data access interface for saving recipes
   * @param foodDataAccess the data access interface for retrieving food information
   * @param presenter the output boundary used for presenting the results
   */
  public CreateRecipeInteractor(
      RecipeDataAccessInterface recipeDataAccess,
      FoodDataAccessInterface foodDataAccess,
      CreateRecipeOutputBoundary presenter) {

    this.recipeDataAccess = recipeDataAccess;
    this.foodDataAccess = foodDataAccess;
    this.presenter = presenter;
  }

  /**
   * Creates a recipe using the provided input data, calculates its nutritional information, and
   * saves it to the user's recipes.
   *
   * @param inputData the input data required to create the recipe
   */
  @Override
  public void execute(CreateRecipeInputData inputData) {

    // Validate that the input data exists.
    if (inputData == null) {
      presenter.prepareFailView("Recipe input data cannot be null.");
      return;
    }

    // Validate the username.
    if (inputData.getUsername() == null || inputData.getUsername().isBlank()) {
      presenter.prepareFailView("Username cannot be empty.");
      return;
    }

    // Ensure each ingredient has a corresponding quantity.
    if (inputData.getIngredients() == null
        || inputData.getQuantities() == null
        || inputData.getIngredients().size() != inputData.getQuantities().size()) {
      presenter.prepareFailView("Invalid ingredient or quantities list.");
      return;
    }

    try {
      // Create the recipe with its name and serving size.
      Recipe recipe = new Recipe(inputData.getName(), inputData.getServingSize());

      // Set the recipe preparation instructions.
      recipe.editInstructions(inputData.getInstructions());

      // Add each ingredient with its corresponding quantity (in grams).
      for (int i = 0; i < inputData.getIngredients().size(); i++) {
        recipe.addIngredient(inputData.getIngredients().get(i), inputData.getQuantities().get(i));
      }

      // Calculate the total nutritional information for the recipe.
      NutritionInfo totalNutrition = recipe.calculateNutrition();

      // Calculate the nutritional information per serving.
      NutritionInfo nutritionPerServing = recipe.calculateNutritionPerServing();

      // Save the completed recipe to the user's saved recipes.
      recipeDataAccess.saveRecipe(inputData.getUsername(), recipe);

      // Prepare the output data for the presenter.
      CreateRecipeOutputData outputData =
          new CreateRecipeOutputData(recipe, totalNutrition, nutritionPerServing);

      // Notify the presenter that recipe creation was successful.
      presenter.prepareSuccessView(outputData);

    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    } catch (RuntimeException e) {
      presenter.prepareFailView(
          "An unexpected error occurred while creating the recipe: " + e.getMessage());
    }
  }

  /**
   * Searches the food database for ingredients matching the given query.
   *
   * @param query the food name or search term
   */
  @Override
  public void searchFoods(String query) {

    // Validate the search query.
    if (query == null || query.isBlank()) {
      presenter.prepareFailView("Search query cannot be empty.");
      return;
    }

    try {
      // Retrieve matching foods from the food data access object.
      List<Ingredient> foods = foodDataAccess.searchFoods(query);

      // Send the search results to the presenter.
      presenter.prepareFoodSearchView(foods);

    } catch (RuntimeException e) {
      presenter.prepareFailView("An error occurred while searching for foods.");
    }
  }

  /**
   * Retrieves the nutritional information for a selected food.
   *
   * @param fdcId the USDA FoodData Central ID of the selected food
   */
  @Override
  public void selectFood(String fdcId) {

    // Validate the food ID.
    if (fdcId == null || fdcId.isBlank()) {
      presenter.prepareFailView("Food ID cannot be empty.");
      return;
    }

    try {
      // Retrieve the selected food and its nutritional information.
      Ingredient ingredient = foodDataAccess.getFoodById(fdcId);

      // Send the selected ingredient to the presenter.
      if (ingredient == null) {
        presenter.prepareFailView("Food not found.");
        return;
      }

      presenter.prepareSelectedFoodView(ingredient);

    } catch (RuntimeException e) {
      presenter.prepareFailView("An error occurred while retrieving food information.");
    }
  }

  @Override
  public void previewNutrition(
      List<Ingredient> ingredients, List<Double> quantities, int servingSize) {

    if (ingredients == null || quantities == null || ingredients.size() != quantities.size()) {
      presenter.prepareFailView("Invalid ingredient or quantities list.");
      return;
    }

    try {
      // A temporary recipe is used only for the calculation and is never saved.
      Recipe preview = new Recipe("Preview", servingSize);
      for (int i = 0; i < ingredients.size(); i++) {
        preview.addIngredient(ingredients.get(i), quantities.get(i));
      }
      presenter.prepareNutritionPreviewView(
          preview.calculateNutrition(), preview.calculateNutritionPerServing());
    } catch (IllegalArgumentException e) {
      presenter.prepareFailView(e.getMessage());
    }
  }
}
