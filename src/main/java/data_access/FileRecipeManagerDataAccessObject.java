package data_access;

import entity.Ingredient;
import entity.NutritionInfo;
import entity.Recipe;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.recipe_manager.RecipeManagerDataAccessInterface;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * File-based implementation of recipe data access. Stores recipes in a JSON file so they remain
 * available after restarting.
 */
public class FileRecipeManagerDataAccessObject implements RecipeManagerDataAccessInterface {

  private final Path recipesFilePath;
  private final List<Recipe> recipes;

  /** Construct a File Recipe Manager Data Access Object. */
  public FileRecipeManagerDataAccessObject(String recipesFilePath) {
    this.recipesFilePath = Paths.get(recipesFilePath);
    this.recipes = new ArrayList<>();
    loadRecipes();
  }

  @Override
  public void save(Recipe recipe) {
    if (recipe == null) {
      throw new IllegalArgumentException("Recipe cannot be null.");
    }

    for (int i = 0; i < recipes.size(); i++) {
      if (recipes.get(i).getRecipeId().equals(recipe.getRecipeId())) {
        recipes.set(i, recipe);
        writeRecipes();
        return;
      }
    }

    recipes.add(recipe);
    writeRecipes();
  }

  @Override
  public Recipe findById(String recipeId) {
    for (Recipe recipe : recipes) {
      if (recipe.getRecipeId().equals(recipeId)) {
        return recipe;
      }
    }
    return null;
  }

  @Override
  public List<Recipe> getAll() {
    return new ArrayList<>(recipes);
  }

  @Override
  public void delete(String recipeId) {
    Recipe recipe = findById(recipeId);

    if (recipe != null) {
      recipes.remove(recipe);
      writeRecipes();
    }
  }

  /** Loads recipes from the JSON file. */
  private void loadRecipes() {
    try {
      if (!Files.exists(recipesFilePath)) {
        return;
      }

      String content = Files.readString(recipesFilePath).trim();

      if (content.isEmpty()) {
        return;
      }

      JSONObject root = new JSONObject(content);
      JSONArray recipeArray = root.getJSONArray("recipes");

      for (int i = 0; i < recipeArray.length(); i++) {
        JSONObject recipeObject = recipeArray.getJSONObject(i);

        Recipe recipe =
            new Recipe(
                recipeObject.getString("recipeId"),
                recipeObject.getString("name"),
                recipeObject.getInt("servingSize"));

        JSONArray ingredients = recipeObject.getJSONArray("ingredients");

        for (int j = 0; j < ingredients.length(); j++) {
          JSONObject ingredientObject = ingredients.getJSONObject(j);

          JSONObject nutritionObject = ingredientObject.getJSONObject("nutrition");

          NutritionInfo nutrition =
              new NutritionInfo(
                  nutritionObject.getDouble("calories"),
                  nutritionObject.getDouble("protein"),
                  nutritionObject.getDouble("carbs"),
                  nutritionObject.getDouble("fat"));

          Ingredient ingredient =
              new Ingredient(
                  ingredientObject.getString("name"),
                  ingredientObject.getString("fdcId"),
                  nutrition);

          double quantity = ingredientObject.getDouble("quantity");

          recipe.addIngredient(ingredient, quantity);
        }

        JSONArray instructionArray = recipeObject.getJSONArray("instructions");

        List<String> instructions = new ArrayList<>();

        for (int j = 0; j < instructionArray.length(); j++) {
          instructions.add(instructionArray.getString(j));
        }

        recipe.editInstructions(instructions);
        recipes.add(recipe);
      }

    } catch (IOException e) {
      throw new RuntimeException("Failed to read recipes JSON.", e);
    }
  }

  /** Writes all recipes to the JSON file. */
  private void writeRecipes() {
    try {
      if (recipesFilePath.getParent() != null) {
        Files.createDirectories(recipesFilePath.getParent());
      }

      JSONArray recipeArray = new JSONArray();

      for (Recipe recipe : recipes) {
        JSONObject recipeObject = new JSONObject();

        recipeObject.put("recipeId", recipe.getRecipeId());
        recipeObject.put("name", recipe.getName());
        recipeObject.put("servingSize", recipe.getServingSize());

        JSONArray ingredients = new JSONArray();

        List<Ingredient> recipeIngredients = recipe.getIngredients();

        List<Double> quantities = recipe.getQuantities();

        for (int i = 0; i < recipeIngredients.size(); i++) {
          Ingredient ingredient = recipeIngredients.get(i);
          NutritionInfo nutrition = ingredient.getNutritionPer100g();

          JSONObject nutritionObject = new JSONObject();
          nutritionObject.put("calories", nutrition.getCalories());
          nutritionObject.put("protein", nutrition.getProtein());
          nutritionObject.put("carbs", nutrition.getCarbs());
          nutritionObject.put("fat", nutrition.getFat());

          JSONObject ingredientObject = new JSONObject();
          ingredientObject.put("name", ingredient.getName());
          ingredientObject.put("fdcId", ingredient.getFdcId());
          ingredientObject.put("quantity", quantities.get(i));
          ingredientObject.put("nutrition", nutritionObject);

          ingredients.put(ingredientObject);
        }

        recipeObject.put("ingredients", ingredients);

        JSONArray instructions = new JSONArray();

        for (String instruction : recipe.getInstructions()) {
          instructions.put(instruction);
        }

        recipeObject.put("instructions", instructions);
        recipeArray.put(recipeObject);
      }

      JSONObject root = new JSONObject();
      root.put("recipes", recipeArray);

      Files.writeString(recipesFilePath, root.toString(2));

    } catch (IOException e) {
      throw new RuntimeException("Failed to save recipes JSON.", e);
    }
  }
}
