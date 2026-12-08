package use_case.create_recipe;

// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.NutritionInfo;

/** The Output Data for the Create Recipe use case. */
public class CreateRecipeOutputData {

  private final Recipe recipe;
  private final NutritionInfo totalNutrition;
  private final NutritionInfo nutritionPerServing;

  /**
   * Creates the output data for the recipe.
   *
   * @param recipe the recipe
   * @param nutritionPerServing the amount of nutrition for each serving
   * @param totalNutrition total nutrition of the recipe
   */
  public CreateRecipeOutputData(
      Recipe recipe, NutritionInfo totalNutrition, NutritionInfo nutritionPerServing) {
    this.recipe = recipe;
    this.totalNutrition = totalNutrition;
    this.nutritionPerServing = nutritionPerServing;
  }

  public Recipe getRecipe() {
    return recipe;
  }

  public NutritionInfo getTotalNutrition() {
    return totalNutrition;
  }

  public NutritionInfo getNutritionPerServing() {
    return nutritionPerServing;
  }
}
