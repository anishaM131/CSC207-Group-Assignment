package interface_adapters.create_recipe;

import use_case.create_recipe.CreateRecipeInputBoundary;
import use_case.create_recipe.CreateRecipeInputData;
// CHECKSTYLE.OFF: ImportOrder
import entity.Ingredient;
import java.util.List;

/** Controller for the Create Recipe use case. */
public class CreateRecipeController {

  private final CreateRecipeInputBoundary interactor;

  /**
   * Creates a new CreateRecipeController.
   *
   * @param interactor the input boundary for the Create Recipe use case
   */
  public CreateRecipeController(CreateRecipeInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Creates a recipe using the provided input data.
   *
   * @param inputData the input data required to create the recipe
   */
  public void createRecipe(CreateRecipeInputData inputData) {
    interactor.execute(inputData);
  }

  /**
   * Searches for foods matching the given query.
   *
   * @param query the food name or search term
   */
  public void searchFoods(String query) {
    interactor.searchFoods(query);
  }

  /**
   * Retrieves nutritional information for a selected food.
   *
   * @param fdcId the USDA FoodData Central ID of the selected food
   */
  public void selectFood(String fdcId) {
    interactor.selectFood(fdcId);
  }

  /**
   * Calculates nutrition for the current ingredients without saving the recipe.
   *
   * @param ingredients the selected ingredients
   * @param quantities the quantity of each ingredient in grams
   * @param servingSize the number of servings
   */
  public void previewNutrition(
      List<Ingredient> ingredients, List<Double> quantities, int servingSize) {

    // Delegate the nutrition calculation to the interactor.
    interactor.previewNutrition(ingredients, quantities, servingSize);
  }
}
