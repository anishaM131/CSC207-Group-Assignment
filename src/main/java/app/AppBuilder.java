package app;

import data_access.CreateRecipeDataAccessAdapter;
import data_access.FileGoalsDataAccessObject;
import data_access.FileRecipeManagerDataAccessObject;
import data_access.InMemoryFoodTrackerDataAccessObject;
import data_access.UsdaFoodDataAccessObject;
import interface_adapters.recipe_manager.RecipeManagerController;
import interface_adapters.recipe_manager.RecipeManagerPresenter;
import interface_adapters.recipe_manager.RecipeManagerViewModel;
import interface_adapters.ViewManagerModel;
import interface_adapters.create_recipe.CreateRecipeController;
import interface_adapters.create_recipe.CreateRecipePresenter;
import interface_adapters.create_recipe.CreateRecipeViewModel;
import interface_adapters.food_tracker.FoodTrackerController;
import interface_adapters.food_tracker.FoodTrackerPresenter;
import interface_adapters.food_tracker.FoodTrackerViewModel;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorController;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorPresenter;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorViewModel;
import use_case.recipe_manager.RecipeManagerInteractor;
import use_case.create_recipe.CreateRecipeInteractor;
import use_case.food_tracker.FoodTrackerInteractor;
import use_case.nutritional_goals_monitor.NutritionalGoalsMonitorInteractor;
import view.CreateRecipeView;
import view.FoodTrackerView;
import view.NutritionalGoalsMonitorView;
import view.RecipeManagerView;
import view.ViewManager;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import javax.swing.*;

/** The AppBuilder class of the application. */
public class AppBuilder {

  private final ViewManagerModel viewManagerModel = new ViewManagerModel();

  // Shared data access objects
  private final InMemoryFoodTrackerDataAccessObject foodTrackerDataAccessObject =
      new InMemoryFoodTrackerDataAccessObject();

  private final FileGoalsDataAccessObject goalsDataAccessObject =
      new FileGoalsDataAccessObject("data/goals.json", foodTrackerDataAccessObject);

  private final FileRecipeManagerDataAccessObject recipeManagerDataAccessObject =
      new FileRecipeManagerDataAccessObject("data/recipes.json");

  // Food Tracker
  private FoodTrackerView foodTrackerView;
  private FoodTrackerViewModel foodTrackerViewModel;

  // Nutritional Goals Monitor
  private NutritionalGoalsMonitorView nutritionalGoalsView;
  private NutritionalGoalsMonitorViewModel nutritionalGoalsViewModel;

  // Recipe Manager
  private RecipeManagerView recipeManagerView;
  private RecipeManagerViewModel recipeManagerViewModel;

  // Create Recipe
  private CreateRecipeView createRecipeView;
  private CreateRecipeViewModel createRecipeViewModel;

  // ---------------- FOOD TRACKER ----------------
  /** Add FoodTracker use case View. */
  public AppBuilder addFoodTrackerView() {
    foodTrackerViewModel = new FoodTrackerViewModel();
    foodTrackerView = new FoodTrackerView(foodTrackerViewModel);
    return this;
  }

  /** Add FoodTracker use case. */
  public AppBuilder addFoodTrackerUseCase() {
    FoodTrackerPresenter presenter = new FoodTrackerPresenter(foodTrackerViewModel);

    FoodTrackerInteractor interactor =
        new FoodTrackerInteractor(foodTrackerDataAccessObject, presenter);

    FoodTrackerController controller = new FoodTrackerController(interactor);

    foodTrackerView.setController(controller);
    return this;
  }

  // ---------------- NUTRITIONAL GOALS MONITOR ----------------
  /** Add NutritionalGoals use case View. */
  public AppBuilder addNutritionalGoalsView() {
    nutritionalGoalsViewModel = new NutritionalGoalsMonitorViewModel();

    nutritionalGoalsView = new NutritionalGoalsMonitorView(nutritionalGoalsViewModel);

    return this;
  }

  /** Add Nutritional Goals use case. */
  public AppBuilder addNutritionalGoalsUseCase() {
    NutritionalGoalsMonitorPresenter presenter =
        new NutritionalGoalsMonitorPresenter(nutritionalGoalsViewModel);

    NutritionalGoalsMonitorInteractor interactor =
        new NutritionalGoalsMonitorInteractor(goalsDataAccessObject, presenter);

    NutritionalGoalsMonitorController controller =
        new NutritionalGoalsMonitorController(interactor);

    nutritionalGoalsView.setController(controller);
    return this;
  }

  // ---------------- RECIPE MANAGER ----------------
  /** Add Recipe Creator use case View. */
  public AppBuilder addRecipeCreatorView() {
    recipeManagerViewModel = new RecipeManagerViewModel();

    createRecipeViewModel = new CreateRecipeViewModel();
    createRecipeView = new CreateRecipeView(createRecipeViewModel);
    createRecipeView.setUsername("default");

    return this;
  }

  /** Add Recipe Creator use case. */
  public AppBuilder addRecipeCreatorUseCase() {

    // Existing Recipe Manager
    RecipeManagerPresenter recipePresenter = new RecipeManagerPresenter(recipeManagerViewModel);

    RecipeManagerInteractor recipeInteractor =
        new RecipeManagerInteractor(recipeManagerDataAccessObject, recipePresenter);

    RecipeManagerController recipeController = new RecipeManagerController(recipeInteractor);

    recipeManagerView = new RecipeManagerView(recipeController, recipeManagerViewModel);

    // USDA API key from the local environment variable
    String apiKey = System.getenv("USDA_API_KEY");

    if (apiKey == null || apiKey.isBlank()) {
      throw new IllegalStateException("USDA_API_KEY environment variable is missing.");
    }

    // USDA food search
    UsdaFoodDataAccessObject usdaDataAccessObject = new UsdaFoodDataAccessObject(apiKey);

    // Connect Create Recipe to the shared Recipe Manager storage
    CreateRecipeDataAccessAdapter recipeAdapter =
        new CreateRecipeDataAccessAdapter(recipeManagerDataAccessObject);

    CreateRecipePresenter createRecipePresenter = new CreateRecipePresenter(createRecipeViewModel);

    CreateRecipeInteractor createRecipeInteractor =
        new CreateRecipeInteractor(recipeAdapter, usdaDataAccessObject, createRecipePresenter);

    CreateRecipeController createRecipeController =
        new CreateRecipeController(createRecipeInteractor);

    createRecipeView.setCreateRecipeController(createRecipeController);

    return this;
  }

  // ---------------- BUILD APPLICATION ----------------
  /** Build View. */
  public JFrame build() {

    ViewManager viewManager =
        new ViewManager(
            viewManagerModel,
            foodTrackerView,
            nutritionalGoalsView,
            recipeManagerView,
            createRecipeView);

    JFrame application = new JFrame("Recipe Creator & Nutrition Tracker");

    application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    application.setContentPane(viewManager);

    viewManagerModel.setActiveView("Food Tracker");

    return application;
  }
}
