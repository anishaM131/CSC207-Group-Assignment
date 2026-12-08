package data_access;

import entity.Ingredient;
import entity.NutritionInfo;
import entity.Recipe;
import org.junit.Test;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/** Test for FileRecipeManagerDataAccessObject. */
public class FileRecipeManagerDataAccessObjectTest {

  @Test
  public void testSaveAndLoadRecipe() throws Exception {
    Path file = Files.createTempFile("recipes", ".json");

    FileRecipeManagerDataAccessObject dao = new FileRecipeManagerDataAccessObject(file.toString());

    Recipe recipe = new Recipe("Chicken and Rice", 2);

    NutritionInfo nutrition = new NutritionInfo(165, 31, 0, 3.6);

    Ingredient ingredient = new Ingredient("Chicken Breast", "12345", nutrition);

    recipe.addIngredient(ingredient, 200);
    recipe.editInstructions(java.util.Arrays.asList("Cook the chicken.", "Prepare the rice."));

    dao.save(recipe);

    FileRecipeManagerDataAccessObject loadedDao =
        new FileRecipeManagerDataAccessObject(file.toString());

    Recipe loadedRecipe = loadedDao.findById(recipe.getRecipeId());

    assertNotNull(loadedRecipe);
    assertEquals("Chicken and Rice", loadedRecipe.getName());
    assertEquals(2, loadedRecipe.getServingSize());
    assertEquals(recipe.getRecipeId(), loadedRecipe.getRecipeId());

    assertEquals(1, loadedRecipe.getIngredients().size());
    assertEquals("Chicken Breast", loadedRecipe.getIngredients().get(0).getName());
    assertEquals("12345", loadedRecipe.getIngredients().get(0).getFdcId());
    assertEquals(200.0, loadedRecipe.getQuantities().get(0), 0.001);

    assertEquals(
        165.0, loadedRecipe.getIngredients().get(0).getNutritionPer100g().getCalories(), 0.001);

    assertEquals(2, loadedRecipe.getInstructions().size());

    Files.deleteIfExists(file);
  }

  @Test
  public void testDeleteRecipe() throws Exception {
    Path file = Files.createTempFile("recipes", ".json");

    FileRecipeManagerDataAccessObject dao = new FileRecipeManagerDataAccessObject(file.toString());

    Recipe recipe = new Recipe("Test Recipe", 1);
    dao.save(recipe);

    dao.delete(recipe.getRecipeId());

    assertNull(dao.findById(recipe.getRecipeId()));
    assertTrue(dao.getAll().isEmpty());

    FileRecipeManagerDataAccessObject loadedDao =
        new FileRecipeManagerDataAccessObject(file.toString());

    assertTrue(loadedDao.getAll().isEmpty());

    Files.deleteIfExists(file);
  }
}
