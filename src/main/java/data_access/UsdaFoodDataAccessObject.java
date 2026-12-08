package data_access;

import entity.Ingredient;
import entity.NutritionInfo;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.create_recipe.FoodDataAccessInterface;
// CHECKSTYLE.OFF: ImportOrder
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Data access object that retrieves foods from the USDA FoodData Central API. */
public class UsdaFoodDataAccessObject implements FoodDataAccessInterface {

  private static final String BASE_URL = "https://api.nal.usda.gov/fdc/v1";
  private static final int PAGE_SIZE = 15;

  // Generic ingredients only. Remove this filter to include branded products.
  private static final String DATA_TYPES = "&dataType=Foundation,SR%20Legacy";

  // Nutrient IDs used by FoodData Central.
  private static final int ENERGY_KCAL = 1008;
  private static final int ENERGY_ATWATER_GENERAL = 2047;
  private static final int ENERGY_ATWATER_SPECIFIC = 2048;
  private static final int PROTEIN = 1003;
  private static final int FAT = 1004;
  private static final int CARBS = 1005;

  private final HttpClient client = HttpClient.newHttpClient();
  private final String apiKey;

  /**
   * Constructs Data access object that retrieves foods from the USDA FoodData Central API.
   *
   * @param apiKey key needed to access external API.
   */
  public UsdaFoodDataAccessObject(String apiKey) {
    if (apiKey == null || apiKey.isBlank()) {
      throw new IllegalArgumentException("A USDA API key is required.");
    }
    this.apiKey = apiKey;
  }

  @Override
  public List<Ingredient> searchFoods(String query) {
    String url =
        BASE_URL
            + "/foods/search?query="
            + encode(query)
            + "&pageSize="
            + PAGE_SIZE
            + DATA_TYPES
            + "&api_key="
            + encode(apiKey);

    JSONObject json = get(url);
    List<Ingredient> results = new ArrayList<>();
    if (json == null) {
      return results;
    }

    JSONArray foods = json.optJSONArray("foods");
    if (foods == null) {
      return results;
    }

    for (int i = 0; i < foods.length(); i++) {
      JSONObject food = foods.getJSONObject(i);
      String name = food.optString("description", "").trim();
      long fdcId = food.optLong("fdcId", -1);
      if (name.isEmpty() || fdcId < 0) {
        continue;
      }
      results.add(
          new Ingredient(
              name, String.valueOf(fdcId), parseNutrients(food.optJSONArray("foodNutrients"))));
    }
    return results;
  }

  @Override
  public Ingredient getFoodById(String fdcId) {
    String url = BASE_URL + "/food/" + encode(fdcId) + "?api_key=" + encode(apiKey);

    JSONObject json = get(url);
    if (json == null) {
      return null;
    }

    String name = json.optString("description", "").trim();
    if (name.isEmpty()) {
      return null;
    }
    return new Ingredient(name, fdcId, parseNutrients(json.optJSONArray("foodNutrients")));
  }

  /** Reads calories, protein, carbs and fat (per 100 g) from either response format. */
  private NutritionInfo parseNutrients(JSONArray nutrients) {
    double calories = 0;
    double fallbackCalories = 0;
    double protein = 0;
    double carbs = 0;
    double fat = 0;

    if (nutrients != null) {
      for (int i = 0; i < nutrients.length(); i++) {
        JSONObject item = nutrients.getJSONObject(i);
        int id;
        double amount;
        String unit;

        JSONObject nested = item.optJSONObject("nutrient");
        if (nested != null) {
          // Format used by the food details endpoint.
          id = nested.optInt("id", -1);
          unit = nested.optString("unitName", "");
          amount = item.optDouble("amount", 0);
        } else {
          // Format used by the search endpoint.
          id = item.optInt("nutrientId", -1);
          unit = item.optString("unitName", "");
          amount = item.optDouble("value", 0);
        }

        if (id == ENERGY_KCAL) {
          calories = amount;
        } else if ((id == ENERGY_ATWATER_GENERAL || id == ENERGY_ATWATER_SPECIFIC)
            && unit.equalsIgnoreCase("kcal")) {
          fallbackCalories = amount;
        } else if (id == PROTEIN) {
          protein = amount;
        } else if (id == FAT) {
          fat = amount;
        } else if (id == CARBS) {
          carbs = amount;
        }
      }
    }

    if (calories == 0) {
      calories = fallbackCalories;
    }
    return new NutritionInfo(calories, protein, carbs, fat);
  }

  /** Sends a GET request. Returns null if the food is not found (404). */
  private JSONObject get(String url) {
    try {
      HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() == 404) {
        return null;
      }
      if (response.statusCode() != 200) {
        throw new RuntimeException("USDA API returned status " + response.statusCode());
      }
      return new JSONObject(response.body());
    } catch (IOException e) {
      throw new RuntimeException("Could not reach the USDA API.", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("USDA request was interrupted.", e);
    }
  }

  private static String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8);
  }
}
