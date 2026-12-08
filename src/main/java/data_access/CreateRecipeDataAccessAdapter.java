package data_access;

import entity.Recipe;
import use_case.recipe_manager.RecipeManagerDataAccessInterface;
import use_case.create_recipe.RecipeDataAccessInterface;

/** Lets the Create Recipe use case save into the shared recipe store. */
public class CreateRecipeDataAccessAdapter implements RecipeDataAccessInterface {

  private final RecipeManagerDataAccessInterface recipeStore;

  /**
   * Construct the create recipe data access adapter.
   *
   * @param recipeStore the recipe storage from RecipeManagerDataAccessInterface
   */
  public CreateRecipeDataAccessAdapter(RecipeManagerDataAccessInterface recipeStore) {
    this.recipeStore = recipeStore;
  }

  @Override
  public void saveRecipe(String username, Recipe recipe) {
    // Recipe has no owner field, so the username is not stored.
    recipeStore.save(recipe);
  }
}
