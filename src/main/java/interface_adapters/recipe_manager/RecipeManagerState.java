package interface_adapters.recipe_manager;

// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.NutritionInfo;
import java.util.ArrayList;
import java.util.List;

/** Stores the current state of the Recipe Manager view. */
public class RecipeManagerState {

  private String message = "";
  private Recipe recipe;
  private List<Recipe> recipes = new ArrayList<>();
  private NutritionInfo nutritionInfo;

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public Recipe getRecipe() {
    return recipe;
  }

  public void setRecipe(Recipe recipe) {
    this.recipe = recipe;
  }

  public List<Recipe> getRecipes() {
    return new ArrayList<>(recipes);
  }

  public void setRecipes(List<Recipe> recipes) {
    this.recipes = recipes == null ? new ArrayList<>() : new ArrayList<>(recipes);
  }

  public NutritionInfo getNutritionInfo() {
    return nutritionInfo;
  }

  public void setNutritionInfo(NutritionInfo nutritionInfo) {
    this.nutritionInfo = nutritionInfo;
  }
}
