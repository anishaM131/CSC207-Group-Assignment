package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** An entity representing a recipe created by a user. */
public class Recipe {

  private final String recipeId;
  private String name;
  private int servingSize;
  private List<Ingredient> ingredients;
  private List<Double> quantities;
  private List<String> instructions;

  /**
   * Creates a new Recipe with a randomly generated ID.
   *
   * @param name the name of the recipe
   * @param servingSize the number of servings
   */
  public Recipe(String name, int servingSize) {
    this(UUID.randomUUID().toString(), name, servingSize);
  }

  /**
   * Creates a Recipe with an existing ID. Used when loading a saved recipe from a file.
   *
   * @param recipeId the recipe ID
   * @param name the name of the recipe
   * @param servingSize the number of servings
   */
  public Recipe(String recipeId, String name, int servingSize) {
    if (recipeId == null || recipeId.isBlank()) {
      throw new IllegalArgumentException("Recipe ID cannot be empty.");
    }
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Recipe name cannot be empty.");
    }
    if (servingSize <= 0) {
      throw new IllegalArgumentException("Serving size must be positive.");
    }

    this.recipeId = recipeId;
    this.name = name;
    this.servingSize = servingSize;
    this.ingredients = new ArrayList<>();
    this.quantities = new ArrayList<>();
    this.instructions = new ArrayList<>();
  }

  public String getRecipeId() {
    return recipeId;
  }

  public String getName() {
    return name;
  }

  public int getServingSize() {
    return servingSize;
  }

  public List<Ingredient> getIngredients() {
    return new ArrayList<>(ingredients);
  }

  public List<Double> getQuantities() {
    return new ArrayList<>(quantities);
  }

  public List<String> getInstructions() {
    return new ArrayList<>(instructions);
  }

  /**
   * Changes the recipe name.
   *
   * @param newName the new recipe name
   */
  public void editName(String newName) {
    if (newName == null || newName.isBlank()) {
      throw new IllegalArgumentException("Recipe name cannot be empty.");
    }

    this.name = newName;
  }

  /**
   * Changes the recipe serving size.
   *
   * @param newServingSize the new number of servings
   */
  public void editServingSize(int newServingSize) {
    if (newServingSize <= 0) {
      throw new IllegalArgumentException("Serving size must be positive.");
    }

    this.servingSize = newServingSize;
  }

  /**
   * Adds an ingredient and its quantity to the recipe.
   *
   * @param ingredient the ingredient to add
   * @param quantity the quantity in grams
   */
  public void addIngredient(Ingredient ingredient, double quantity) {
    if (ingredient == null || quantity <= 0) {
      throw new IllegalArgumentException("Invalid ingredient or quantity.");
    }

    ingredients.add(ingredient);
    quantities.add(quantity);
  }

  /**
   * Removes an ingredient from the recipe.
   *
   * @param ingredient the ingredient to remove
   */
  public void removeIngredient(Ingredient ingredient) {
    if (ingredient == null) {
      throw new IllegalArgumentException("Cannot remove empty ingredient.");
    }

    for (int i = 0; i < ingredients.size(); i++) {
      if (ingredients.get(i).getFdcId().equals(ingredient.getFdcId())) {
        ingredients.remove(i);
        quantities.remove(i);
        return;
      }
    }
  }

  /**
   * Changes the quantity of an existing ingredient.
   *
   * @param ingredient the ingredient to modify
   * @param newQuantity the new quantity in grams
   */
  public void editIngredientQuantity(Ingredient ingredient, double newQuantity) {
    if (ingredient == null || newQuantity <= 0) {
      throw new IllegalArgumentException("Invalid ingredient or quantity.");
    }

    for (int i = 0; i < ingredients.size(); i++) {
      if (ingredients.get(i).getFdcId().equals(ingredient.getFdcId())) {
        quantities.set(i, newQuantity);
        return;
      }
    }

    throw new IllegalArgumentException("Ingredient not found.");
  }

  /**
   * Replaces the recipe instructions.
   *
   * @param newInstructions the updated instructions
   */
  public void editInstructions(List<String> newInstructions) {
    if (newInstructions == null) {
      throw new IllegalArgumentException("Instructions cannot be null.");
    }

    this.instructions = new ArrayList<>(newInstructions);
  }

  /**
   * Calculates the total nutritional information based on all ingredients and their quantities.
   *
   * @return total nutritional information for the recipe
   */
  public NutritionInfo calculateNutrition() {
    NutritionInfo total = new NutritionInfo(0, 0, 0, 0);

    for (int i = 0; i < ingredients.size(); i++) {
      NutritionInfo nutrition = ingredients.get(i).getNutritionPer100g();

      double multiplier = quantities.get(i) / 100.0;

      NutritionInfo adjusted = nutrition.scale(multiplier);

      total = total.add(adjusted);
    }

    return total;
  }

  /**
   * Calculates the nutritional information per serving.
   *
   * @return nutritional information for one serving
   */
  public NutritionInfo calculateNutritionPerServing() {
    return calculateNutrition().scale(1.0 / servingSize);
  }

  /**
   * Creates an independent copy of this recipe.
   *
   * @return a new recipe with the same ingredients and instructions
   */
  public Recipe copy() {
    Recipe newRecipe = new Recipe("Copy of " + this.name, this.servingSize);

    newRecipe.ingredients = new ArrayList<>(this.ingredients);
    newRecipe.quantities = new ArrayList<>(this.quantities);
    newRecipe.instructions = new ArrayList<>(this.instructions);

    return newRecipe;
  }
}
