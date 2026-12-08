package use_case.recipe_manager;

import entity.Recipe;
import java.util.List;

/** Interface for accessing and managing saved recipes. */
public interface RecipeManagerDataAccessInterface {

  /**
   * Saves a recipe.
   *
   * @param recipe the recipe to save
   */
  void save(Recipe recipe);

  /**
   * Finds a recipe using its unique ID.
   *
   * @param recipeId the ID of the recipe
   * @return the matching recipe, or null if not found
   */
  Recipe findById(String recipeId);

  /**
   * Retrieves all saved recipes.
   *
   * @return a list of saved recipes
   */
  List<Recipe> getAll();

  /**
   * Deletes a recipe using its unique ID.
   *
   * @param recipeId the ID of the recipe to delete
   */
  void delete(String recipeId);
}
