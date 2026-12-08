package use_case.recipe_manager;

// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.Ingredient;

import java.util.List;

/** Stores the input data required for recipe management. */
public class RecipeManagerInputData {
  /** Allows choice of action. */
  public enum Action {
    ADD_RECIPE,
    GET_RECIPES,
    FIND_RECIPE,
    COPY_RECIPE,
    EDIT_RECIPE,
    ADD_INGREDIENT,
    REMOVE_INGREDIENT,
    EDIT_INGREDIENT_QUANTITY,
    EDIT_SERVING_SIZE,
    GET_NUTRITION,
    GET_NUTRITION_PER_SERVING,
    GET_SERVING_SIZE,
    DELETE_RECIPE
  }

  private final Action action;
  private final String recipeId;
  private final Recipe recipe;
  private final String newName;
  private final List<String> instructions;
  private final Ingredient ingredient;
  private final double quantity;
  private final int servingSize;

  /**
   * Construct the input data for recipe manager use case.
   *
   * @param recipe the recipe
   * @param quantity the quantity
   * @param servingSize the serving size
   * @param instructions the instructions
   * @param recipeId the ID of the recipe
   * @param ingredient the ingredient
   * @param newName the new name of the recipe
   * @param action the action
   */
  public RecipeManagerInputData(
      Action action,
      String recipeId,
      Recipe recipe,
      String newName,
      List<String> instructions,
      Ingredient ingredient,
      double quantity,
      int servingSize) {

    this.action = action;
    this.recipeId = recipeId;
    this.recipe = recipe;
    this.newName = newName;
    this.instructions = instructions;
    this.ingredient = ingredient;
    this.quantity = quantity;
    this.servingSize = servingSize;
  }

  public Action getAction() {
    return action;
  }

  public String getRecipeId() {
    return recipeId;
  }

  public Recipe getRecipe() {
    return recipe;
  }

  public String getNewName() {
    return newName;
  }

  public List<String> getInstructions() {
    return instructions;
  }

  public Ingredient getIngredient() {
    return ingredient;
  }

  public double getQuantity() {
    return quantity;
  }

  public int getServingSize() {
    return servingSize;
  }
}
