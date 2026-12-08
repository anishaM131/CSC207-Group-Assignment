package interface_adapters.create_recipe;

// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.Ingredient;
import entity.NutritionInfo;
import java.util.ArrayList;
import java.util.List;

/** State for the Create Recipe use case. */
public class CreateRecipeState {

  private String name = "";
  private int servingSize = 1;
  private List<String> instructions = new ArrayList<>();

  private List<Ingredient> searchResults = new ArrayList<>();
  private List<Ingredient> selectedIngredients = new ArrayList<>();
  private List<Double> quantities = new ArrayList<>();

  private String error;
  private Recipe createdRecipe;
  private Ingredient selectedFood;

  private NutritionInfo totalNutrition;
  private NutritionInfo nutritionPerServing;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getServingSize() {
    return servingSize;
  }

  public void setServingSize(int servingSize) {
    this.servingSize = servingSize;
  }

  public List<String> getInstructions() {
    return new ArrayList<>(instructions);
  }

  public void setInstructions(List<String> instructions) {
    this.instructions = new ArrayList<>(instructions);
  }

  public List<Ingredient> getSearchResults() {
    return new ArrayList<>(searchResults);
  }

  public void setSearchResults(List<Ingredient> searchResults) {
    this.searchResults = new ArrayList<>(searchResults);
  }

  public List<Ingredient> getSelectedIngredients() {
    return new ArrayList<>(selectedIngredients);
  }

  public void setSelectedIngredients(List<Ingredient> selectedIngredients) {
    this.selectedIngredients = new ArrayList<>(selectedIngredients);
  }

  public List<Double> getQuantities() {
    return new ArrayList<>(quantities);
  }

  public void setQuantities(List<Double> quantities) {
    this.quantities = new ArrayList<>(quantities);
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  public Recipe getCreatedRecipe() {
    return createdRecipe;
  }

  public void setCreatedRecipe(Recipe createdRecipe) {
    this.createdRecipe = createdRecipe;
  }

  public Ingredient getSelectedFood() {
    return selectedFood;
  }

  public void setSelectedFood(Ingredient selectedFood) {
    this.selectedFood = selectedFood;
  }

  public NutritionInfo getTotalNutrition() {
    return totalNutrition;
  }

  public void setTotalNutrition(NutritionInfo totalNutrition) {
    this.totalNutrition = totalNutrition;
  }

  public NutritionInfo getNutritionPerServing() {
    return nutritionPerServing;
  }

  public void setNutritionPerServing(NutritionInfo nutritionPerServing) {
    this.nutritionPerServing = nutritionPerServing;
  }
}
