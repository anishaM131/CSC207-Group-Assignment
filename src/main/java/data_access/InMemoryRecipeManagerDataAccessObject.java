package data_access;

import entity.Recipe;
import use_case.recipe_manager.RecipeManagerDataAccessInterface;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import java.util.ArrayList;
import java.util.List;

/** In-memory implementation of recipe data access. */
public class InMemoryRecipeManagerDataAccessObject implements RecipeManagerDataAccessInterface {

  private final List<Recipe> recipes;

  /** Construct InMemoryRecipeManagerDataAccessObject. */
  public InMemoryRecipeManagerDataAccessObject() {
    this.recipes = new ArrayList<>();
  }

  /**
   * Saves a recipe.
   *
   * @param recipe the recipe to save
   */
  @Override
  public void save(Recipe recipe) {
    if (recipe == null) {
      throw new IllegalArgumentException("Recipe cannot be null.");
    }

    recipes.add(recipe);
  }

  /**
   * Finds a recipe using its unique ID.
   *
   * @param recipeId the ID of the recipe
   * @return the matching recipe, or null if not found
   */
  @Override
  public Recipe findById(String recipeId) {
    for (Recipe recipe : recipes) {
      if (recipe.getRecipeId().equals(recipeId)) {
        return recipe;
      }
    }

    return null;
  }

  /**
   * Retrieves all saved recipes.
   *
   * @return a list of saved recipes
   */
  @Override
  public List<Recipe> getAll() {
    return new ArrayList<>(recipes);
  }

  /**
   * Deletes a recipe using its unique ID.
   *
   * @param recipeId the ID of the recipe to delete
   */
  @Override
  public void delete(String recipeId) {
    Recipe recipe = findById(recipeId);

    if (recipe != null) {
      recipes.remove(recipe);
    }
  }
}
