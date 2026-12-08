package interface_adapters.recipe_manager;

// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.Ingredient;

import data_access.UsdaFoodDataAccessObject;

import use_case.recipe_manager.RecipeManagerInputBoundary;
import use_case.recipe_manager.RecipeManagerInputData;

import java.util.List;

/** Controller for the Recipe Manager use case. Also provides USDA food search functionality. */
public class RecipeManagerController {

  private final RecipeManagerInputBoundary interactor;
  private final UsdaFoodDataAccessObject foodDataAccess;

  /** Construct the controller for the recipe manager use case. */
  public RecipeManagerController(RecipeManagerInputBoundary interactor) {
    this.interactor = interactor;

    String apiKey = System.getenv("USDA_API_KEY");

    if (apiKey == null || apiKey.isBlank()) {
      throw new IllegalStateException("USDA_API_KEY environment variable is missing.");
    }

    this.foodDataAccess = new UsdaFoodDataAccessObject(apiKey);
  }

  /** Searches USDA FoodData Central for ingredients. */
  public List<Ingredient> searchFoods(String query) {
    if (query == null || query.isBlank()) {
      throw new IllegalArgumentException("Enter a food to search for.");
    }

    return foodDataAccess.searchFoods(query);
  }

  /** Retrieves the complete nutritional information for a USDA food. */
  public Ingredient selectFood(String fdcId) {
    if (fdcId == null || fdcId.isBlank()) {
      throw new IllegalArgumentException("Select a valid food.");
    }

    Ingredient ingredient = foodDataAccess.getFoodById(fdcId);

    if (ingredient == null) {
      throw new IllegalArgumentException("Could not retrieve the selected food.");
    }

    return ingredient;
  }

  /** Add recipe for recipe manager use case. */
  public void addRecipe(Recipe recipe) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.ADD_RECIPE, null, recipe, null, null, null, 0, 0));
  }

  /** Get the saved recipes for recipe manager use case. */
  public void getSavedRecipes() {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.GET_RECIPES, null, null, null, null, null, 0, 0));
  }

  /** Find the recipe for recipe manager use case. */
  public void findRecipe(String recipeId) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.FIND_RECIPE, recipeId, null, null, null, null, 0, 0));
  }

  /** Copy the recipe for recipe manager use case. */
  public void copyRecipe(String recipeId) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.COPY_RECIPE, recipeId, null, null, null, null, 0, 0));
  }

  /** Edit the recipe for the recipe manager use case. */
  public void editRecipe(String recipeId, String newName, List<String> instructions) {

    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.EDIT_RECIPE,
            recipeId,
            null,
            newName,
            instructions,
            null,
            0,
            0));
  }

  /** Add ingredient to recipe for recipe manager use case. */
  public void addIngredient(String recipeId, Ingredient ingredient, double quantity) {

    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.ADD_INGREDIENT,
            recipeId,
            null,
            null,
            null,
            ingredient,
            quantity,
            0));
  }

  /** Remove an ingredient from a recipe for recipe manager use case. */
  public void removeIngredient(String recipeId, Ingredient ingredient) {

    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.REMOVE_INGREDIENT,
            recipeId,
            null,
            null,
            null,
            ingredient,
            0,
            0));
  }

  /** Edit the quantity of the recipe for recipe manager use case. */
  public void editIngredientQuantity(String recipeId, Ingredient ingredient, double newQuantity) {

    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.EDIT_INGREDIENT_QUANTITY,
            recipeId,
            null,
            null,
            null,
            ingredient,
            newQuantity,
            0));
  }

  /** Edit the serving size for recipe manager use case. */
  public void editServingSize(String recipeId, int servingSize) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.EDIT_SERVING_SIZE,
            recipeId,
            null,
            null,
            null,
            null,
            0,
            servingSize));
  }

  /** Get serving size for recipe manager use case. */
  public void getServingSize(String recipeId) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.GET_SERVING_SIZE,
            recipeId,
            null,
            null,
            null,
            null,
            0,
            0));
  }

  /** Get recipe nutrition for recipe manager use case. */
  public void getRecipeNutrition(String recipeId) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.GET_NUTRITION, recipeId, null, null, null, null, 0, 0));
  }

  /** Get nutrition per serving for recipe manager use case. */
  public void getNutritionPerServing(String recipeId) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.GET_NUTRITION_PER_SERVING,
            recipeId,
            null,
            null,
            null,
            null,
            0,
            0));
  }

  /** Delete a recipe for recipe manager use case. */
  public void deleteRecipe(String recipeId) {
    interactor.execute(
        new RecipeManagerInputData(
            RecipeManagerInputData.Action.DELETE_RECIPE, recipeId, null, null, null, null, 0, 0));
  }
}
