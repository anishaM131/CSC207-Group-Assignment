package use_case.create_recipe;

import entity.Ingredient;
import entity.NutritionInfo;
import java.util.List;

/** The Output Boundary for the Create Recipe use case. */
public interface CreateRecipeOutputBoundary {

  /** Prepares the success view of create recipe use case. */
  void prepareSuccessView(CreateRecipeOutputData outputData);

  /** Prepares the fail view of create recipe use case. */
  void prepareFailView(String errorMessage);

  /**
   * Prepares the view with the results of a food search.
   *
   * @param foods the list of matching ingredients
   */
  void prepareFoodSearchView(List<Ingredient> foods);

  /**
   * Prepares the view with the selected food and its nutritional information.
   *
   * @param ingredient the selected ingredient
   */
  void prepareSelectedFoodView(Ingredient ingredient);

  /**
   * Prepares the view with a nutrition preview for an unsaved recipe.
   *
   * @param totalNutrition nutrition for the whole recipe
   * @param nutritionPerServing nutrition for one serving
   */
  void prepareNutritionPreviewView(NutritionInfo totalNutrition, NutritionInfo nutritionPerServing);
}
