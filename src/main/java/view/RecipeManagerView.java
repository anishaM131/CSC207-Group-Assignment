package view;

// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.Ingredient;
import entity.NutritionInfo;

import interface_adapters.recipe_manager.RecipeManagerController;
import interface_adapters.recipe_manager.RecipeManagerState;
import interface_adapters.recipe_manager.RecipeManagerViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The View for the Recipe Manager Use Case. */
public class RecipeManagerView extends JPanel implements PropertyChangeListener {

  private final RecipeManagerController controller;
  private final RecipeManagerViewModel viewModel;

  private final DefaultListModel<Recipe> recipeListModel;
  private final JList<Recipe> recipeList;

  private final JTextField createNameField;
  private final JTextField createServingSizeField;
  private final JTextArea instructionsArea;

  // USDA search components
  private final JTextField foodSearchField;
  private final JComboBox<Ingredient> searchResultsSelector;
  private final JTextField quantityField;
  private Ingredient selectedFood;

  // Ingredients already in the recipe
  private final JComboBox<Ingredient> ingredientSelector;

  // Ingredients temporarily stored while creating a recipe
  private final List<Ingredient> draftIngredients;
  private final List<Double> draftQuantities;

  private final JLabel messageLabel;
  private final JLabel nutritionLabel;
  private final JLabel servingSizeLabel;
  private final JLabel selectedFoodLabel;

  private boolean updatingRecipeList = false;
  private boolean editMode = false;

  /** Construct the View for Recipe Manager Use Case. */
  public RecipeManagerView(RecipeManagerController controller, RecipeManagerViewModel viewModel) {

    this.controller = controller;
    this.viewModel = viewModel;

    recipeListModel = new DefaultListModel<>();
    recipeList = new JList<>(recipeListModel);

    createNameField = new JTextField(15);
    createServingSizeField = new JTextField(5);
    instructionsArea = new JTextArea(5, 20);

    foodSearchField = new JTextField(15);
    searchResultsSelector = new JComboBox<>();
    quantityField = new JTextField(6);
    ingredientSelector = new JComboBox<>();

    draftIngredients = new ArrayList<>();
    draftQuantities = new ArrayList<>();

    messageLabel = new JLabel("Welcome to Recipe Manager.");
    nutritionLabel = new JLabel("Nutrition information will appear here.");
    servingSizeLabel = new JLabel("Serving size: ");
    selectedFoodLabel = new JLabel("No food selected.");

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    buildView();

    viewModel.addPropertyChangeListener(this);
    controller.getSavedRecipes();
  }

  private void buildView() {
    JLabel title = new JLabel("Recipe Creator and Nutrition Tracker", SwingConstants.CENTER);

    title.setFont(new Font("Arial", Font.BOLD, 22));
    add(title, BorderLayout.NORTH);

    JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 10));

    mainPanel.add(buildRecipeListPanel());

    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

    rightPanel.add(buildRecipeForm());
    rightPanel.add(buildNutritionPanel());

    mainPanel.add(rightPanel);

    add(new JScrollPane(mainPanel), BorderLayout.CENTER);
    add(messageLabel, BorderLayout.SOUTH);
  }

  private JPanel buildRecipeListPanel() {
    JPanel panel = new JPanel(new BorderLayout(5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Saved Recipes"));

    recipeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    recipeList.setCellRenderer((list, recipe, index, selected, focused) -> {
      JLabel label = new JLabel(recipe.getName());
      label.setOpaque(true);
      label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

      if (selected) {
        label.setBackground(list.getSelectionBackground());
        label.setForeground(list.getSelectionForeground());
      } else {
        label.setBackground(list.getBackground());
        label.setForeground(list.getForeground());
      }

      return label;
    });

    recipeList.addListSelectionListener(event -> {
      if (!event.getValueIsAdjusting() && !updatingRecipeList) {

        Recipe selected = recipeList.getSelectedValue();

        if (selected != null) {
          editMode = false;
          populateRecipeForm(selected);
        }
      }
    });

    panel.add(new JScrollPane(recipeList), BorderLayout.CENTER);

    JPanel buttons = new JPanel(new GridLayout(0, 2, 5, 5));

    JButton copyButton = new JButton("Copy Recipe");
    JButton deleteButton = new JButton("Delete Recipe");
    JButton editButton = new JButton("Edit Recipe");
    JButton refreshButton = new JButton("Refresh Recipes");

    copyButton.addActionListener(event -> copyRecipe());
    deleteButton.addActionListener(event -> deleteRecipe());
    editButton.addActionListener(event -> beginEditRecipe());
    refreshButton.addActionListener(event -> controller.getSavedRecipes());

    buttons.add(copyButton);
    buttons.add(deleteButton);
    buttons.add(editButton);
    buttons.add(refreshButton);

    panel.add(buttons, BorderLayout.SOUTH);

    return panel;
  }

  private JPanel buildRecipeForm() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createTitledBorder("Recipe Details"));

    JPanel recipeFields = new JPanel(new GridLayout(0, 2, 5, 5));

    recipeFields.add(new JLabel("Recipe name:"));
    recipeFields.add(createNameField);

    recipeFields.add(new JLabel("Servings:"));
    recipeFields.add(createServingSizeField);

    panel.add(recipeFields);

    instructionsArea.setLineWrap(true);
    instructionsArea.setWrapStyleWord(true);

    JPanel instructionsPanel = new JPanel(new BorderLayout());
    instructionsPanel.setBorder(BorderFactory.createTitledBorder("Instructions (one per line)"));

    instructionsPanel.add(new JScrollPane(instructionsArea), BorderLayout.CENTER);

    panel.add(instructionsPanel);

    panel.add(buildFoodSearchPanel());

    panel.add(new JLabel("Ingredients in this recipe:"));
    panel.add(ingredientSelector);
    panel.add(createIngredientButtons());

    JButton saveButton = new JButton("Save Recipe");
    saveButton.addActionListener(event -> saveRecipe());

    panel.add(saveButton);

    setRecipeFormEnabled(true);

    return panel;
  }

  /** Builds the USDA food search interface. */
  private JPanel buildFoodSearchPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createTitledBorder("USDA Food Search"));

    JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

    searchPanel.add(new JLabel("Search food:"), BorderLayout.WEST);
    searchPanel.add(foodSearchField, BorderLayout.CENTER);

    JButton searchButton = new JButton("Search");
    searchButton.addActionListener(event -> searchFoods());

    searchPanel.add(searchButton, BorderLayout.EAST);

    panel.add(searchPanel);

    panel.add(new JLabel("Search results:"));

    searchResultsSelector.setRenderer((list, ingredient, index, selected, focused) -> {
      JLabel label = new JLabel(ingredient == null ? "" : ingredient.getName());

      label.setOpaque(true);

      if (selected) {
        label.setBackground(list.getSelectionBackground());
        label.setForeground(list.getSelectionForeground());
      } else {
        label.setBackground(list.getBackground());
        label.setForeground(list.getForeground());
      }

      return label;
    });

    panel.add(searchResultsSelector);

    JButton selectFoodButton = new JButton("Select Food");

    selectFoodButton.addActionListener(event -> selectFood());

    panel.add(selectFoodButton);
    panel.add(selectedFoodLabel);

    JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    quantityPanel.add(new JLabel("Quantity (grams):"));
    quantityPanel.add(quantityField);

    JButton addIngredientButton = new JButton("Add Ingredient");

    addIngredientButton.addActionListener(event -> addIngredient());

    quantityPanel.add(addIngredientButton);
    panel.add(quantityPanel);

    return panel;
  }

  private JPanel createIngredientButtons() {
    JPanel ingredientButtons = new JPanel(new GridLayout(1, 2, 5, 5));

    JButton removeIngredientButton = new JButton("Remove Ingredient");

    JButton updateQuantityButton = new JButton("Update Quantity");

    removeIngredientButton.addActionListener(event -> removeIngredient());

    updateQuantityButton.addActionListener(event -> editIngredientQuantity());

    ingredientButtons.add(removeIngredientButton);
    ingredientButtons.add(updateQuantityButton);

    return ingredientButtons;
  }

  private JPanel buildNutritionPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(BorderFactory.createTitledBorder("Nutrition Information"));

    JButton totalNutritionButton = new JButton("Calculate Total Nutrition");

    JButton perServingButton = new JButton("Calculate Nutrition Per Serving");

    totalNutritionButton.addActionListener(event -> getRecipeNutrition());

    perServingButton.addActionListener(event -> getNutritionPerServing());

    panel.add(totalNutritionButton);
    panel.add(perServingButton);
    panel.add(servingSizeLabel);
    panel.add(nutritionLabel);

    return panel;
  }

  /** Searches USDA FoodData Central. */
  private void searchFoods() {
    String query = foodSearchField.getText().trim();

    if (query.isEmpty()) {
      showError("Enter a food name to search.");
      return;
    }

    try {
      List<Ingredient> results = controller.searchFoods(query);

      searchResultsSelector.removeAllItems();
      selectedFood = null;
      selectedFoodLabel.setText("No food selected.");

      for (Ingredient ingredient : results) {
        searchResultsSelector.addItem(ingredient);
      }

      if (results.isEmpty()) {
        messageLabel.setText("No matching foods were found.");
      } else {
        messageLabel.setText(results.size() + " food results found.");
      }

    } catch (RuntimeException exception) {
      showError(
          exception.getMessage() == null ? "Could not search USDA foods." : exception.getMessage());
    }
  }

  /** Retrieves the complete nutrition information for the selected food. */
  private void selectFood() {
    Ingredient searchResult = (Ingredient) searchResultsSelector.getSelectedItem();

    if (searchResult == null) {
      showError("Select a food from the search results.");
      return;
    }

    try {
      selectedFood = controller.selectFood(searchResult.getFdcId());

      selectedFoodLabel.setText("Selected: " + selectedFood.getName());

      messageLabel.setText("Food selected. Enter its quantity in grams.");

    } catch (RuntimeException exception) {
      showError(
          exception.getMessage() == null
              ? "Could not retrieve food information."
              : exception.getMessage());
    }
  }

  private void setRecipeFormEnabled(boolean enabled) {
    createNameField.setEnabled(enabled);
    createServingSizeField.setEnabled(enabled);
    instructionsArea.setEnabled(enabled);

    foodSearchField.setEnabled(enabled);
    searchResultsSelector.setEnabled(enabled);
    quantityField.setEnabled(enabled);
  }

  private void populateRecipeForm(Recipe recipe) {
    createNameField.setText(recipe.getName());

    createServingSizeField.setText(String.valueOf(recipe.getServingSize()));

    instructionsArea.setText(String.join("\n", recipe.getInstructions()));

    setRecipeFormEnabled(editMode);
    updateIngredientSelector(recipe);

    servingSizeLabel.setText("Serving size: " + recipe.getServingSize());

    messageLabel.setText("Selected recipe: " + recipe.getName());
  }

  private void beginEditRecipe() {
    Recipe recipe = getSelectedRecipe();

    if (recipe == null) {
      return;
    }

    editMode = true;
    setRecipeFormEnabled(true);

    messageLabel.setText("Editing " + recipe.getName() + ". Make changes and click Save Recipe.");
  }

  private void saveRecipe() {
    String name = createNameField.getText().trim();
    String servingInput = createServingSizeField.getText().trim();

    if (name.isEmpty()) {
      showError("Please enter a recipe name.");
      return;
    }

    try {
      int servingSize = Integer.parseInt(servingInput);

      if (servingSize <= 0) {
        showError("Serving size must be greater than zero.");
        return;
      }

      List<String> instructions = Arrays.asList(instructionsArea.getText().split("\\R"));

      if (editMode) {
        Recipe selected = getSelectedRecipe();

        if (selected == null) {
          return;
        }

        controller.editRecipe(selected.getRecipeId(), name, instructions);

        controller.editServingSize(selected.getRecipeId(), servingSize);

        editMode = false;
        setRecipeFormEnabled(false);

        messageLabel.setText("Recipe changes saved successfully!");

      } else {
        Recipe recipe = new Recipe(name, servingSize);
        recipe.editInstructions(instructions);

        for (int i = 0; i < draftIngredients.size(); i++) {
          recipe.addIngredient(draftIngredients.get(i), draftQuantities.get(i));
        }

        controller.addRecipe(recipe);
        clearCreateForm();

        messageLabel.setText("Recipe saved successfully!");
      }

      controller.getSavedRecipes();

    } catch (NumberFormatException exception) {
      showError("Please enter a valid numerical serving size.");
    } catch (IllegalArgumentException exception) {
      showError(exception.getMessage());
    }
  }

  /** Adds the selected USDA ingredient to the recipe. */
  private void addIngredient() {
    if (selectedFood == null) {
      showError("Search for and select a USDA food first.");
      return;
    }

    try {
      double quantity = Double.parseDouble(quantityField.getText().trim());

      if (quantity <= 0) {
        showError("Quantity must be greater than zero.");
        return;
      }

      if (editMode) {
        Recipe selected = getSelectedRecipe();

        if (selected == null) {
          return;
        }

        controller.addIngredient(selected.getRecipeId(), selectedFood, quantity);

        messageLabel.setText("USDA ingredient added to saved recipe.");

      } else {
        draftIngredients.add(selectedFood);
        draftQuantities.add(quantity);

        ingredientSelector.addItem(selectedFood);

        messageLabel.setText("Ingredient added. It will be saved with the recipe.");
      }

      selectedFood = null;
      selectedFoodLabel.setText("No food selected.");
      quantityField.setText("");

      if (editMode) {
        controller.findRecipe(getSelectedRecipe().getRecipeId());
      }

    } catch (NumberFormatException exception) {
      showError("Enter a valid ingredient quantity.");
    } catch (IllegalArgumentException exception) {
      showError(exception.getMessage());
    }
  }

  private void clearCreateForm() {
    createNameField.setText("");
    createServingSizeField.setText("");
    instructionsArea.setText("");

    foodSearchField.setText("");
    searchResultsSelector.removeAllItems();

    quantityField.setText("");
    selectedFood = null;
    selectedFoodLabel.setText("No food selected.");

    draftIngredients.clear();
    draftQuantities.clear();

    ingredientSelector.removeAllItems();

    editMode = false;
    setRecipeFormEnabled(true);
  }

  private void copyRecipe() {
    Recipe recipe = getSelectedRecipe();

    if (recipe != null) {
      controller.copyRecipe(recipe.getRecipeId());
    }
  }

  private void deleteRecipe() {
    Recipe recipe = getSelectedRecipe();

    if (recipe == null) {
      return;
    }

    int choice =
        JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete " + recipe.getName() + "?",
            "Delete Recipe",
            JOptionPane.YES_NO_OPTION);

    if (choice == JOptionPane.YES_OPTION) {
      controller.deleteRecipe(recipe.getRecipeId());
      clearCreateForm();
    }
  }

  private void removeIngredient() {
    if (!editMode) {
      showError("Click Edit Recipe before removing ingredients.");
      return;
    }

    Recipe recipe = getSelectedRecipe();

    if (recipe == null) {
      return;
    }

    Ingredient ingredient = (Ingredient) ingredientSelector.getSelectedItem();

    if (ingredient == null) {
      showError("Please select an ingredient to remove.");
      return;
    }

    int confirmation =
        JOptionPane.showConfirmDialog(
            this,
            "Remove " + ingredient.getName() + " from this recipe?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION);

    if (confirmation == JOptionPane.YES_OPTION) {
      controller.removeIngredient(recipe.getRecipeId(), ingredient);

      controller.findRecipe(recipe.getRecipeId());
    }
  }

  private void editIngredientQuantity() {
    if (!editMode) {
      showError("Click Edit Recipe before updating ingredient quantities.");
      return;
    }

    Recipe recipe = getSelectedRecipe();

    if (recipe == null) {
      return;
    }

    Ingredient ingredient = (Ingredient) ingredientSelector.getSelectedItem();

    if (ingredient == null) {
      showError("Please select an ingredient.");
      return;
    }

    try {
      double newQuantity = Double.parseDouble(quantityField.getText().trim());

      if (newQuantity <= 0) {
        showError("Quantity must be greater than zero.");
        return;
      }

      controller.editIngredientQuantity(recipe.getRecipeId(), ingredient, newQuantity);

      controller.findRecipe(recipe.getRecipeId());

    } catch (NumberFormatException exception) {
      showError("Please enter a valid quantity.");
    }
  }

  private void getRecipeNutrition() {
    Recipe recipe = getSelectedRecipe();

    if (recipe != null) {
      controller.getRecipeNutrition(recipe.getRecipeId());
    }
  }

  private void getNutritionPerServing() {
    Recipe recipe = getSelectedRecipe();

    if (recipe != null) {
      controller.getNutritionPerServing(recipe.getRecipeId());
    }
  }

  private Recipe getSelectedRecipe() {
    Recipe recipe = recipeList.getSelectedValue();

    if (recipe == null) {
      showError("Please select a recipe first.");
    }

    return recipe;
  }

  private void updateIngredientSelector(Recipe recipe) {
    ingredientSelector.removeAllItems();

    for (Ingredient ingredient : recipe.getIngredients()) {
      ingredientSelector.addItem(ingredient);
    }

    ingredientSelector.setRenderer((list, ingredient, index, selected, focused) -> {
      JLabel label = new JLabel(ingredient == null ? "" : ingredient.getName());

      label.setOpaque(true);

      if (selected) {
        label.setBackground(list.getSelectionBackground());
        label.setForeground(list.getSelectionForeground());
      } else {
        label.setBackground(list.getBackground());
        label.setForeground(list.getForeground());
      }

      return label;
    });
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    if ("state".equals(event.getPropertyName())) {
      SwingUtilities.invokeLater(this::refreshView);
    }
  }

  private void refreshView() {
    RecipeManagerState state = viewModel.getState();

    String selectedId = null;

    Recipe previousSelection = recipeList.getSelectedValue();

    if (previousSelection != null) {
      selectedId = previousSelection.getRecipeId();
    }

    if (state.getRecipe() != null) {
      selectedId = state.getRecipe().getRecipeId();
    }

    updatingRecipeList = true;

    try {
      recipeListModel.clear();

      for (Recipe recipe : state.getRecipes()) {
        recipeListModel.addElement(recipe);
      }

      if (selectedId != null) {
        for (int i = 0; i < recipeListModel.size(); i++) {
          Recipe recipe = recipeListModel.getElementAt(i);

          if (recipe.getRecipeId().equals(selectedId)) {
            recipeList.setSelectedIndex(i);
            break;
          }
        }
      }
    } finally {
      updatingRecipeList = false;
    }

    Recipe selected = recipeList.getSelectedValue();

    if (selected != null) {
      populateRecipeForm(selected);
    }

    if (state.getNutritionInfo() != null) {
      displayNutrition(state.getNutritionInfo());
    }

    if (state.getMessage() != null) {
      messageLabel.setText(state.getMessage());
    }
  }

  private void displayNutrition(NutritionInfo nutrition) {
    nutritionLabel.setText(
        String.format(
            "<html>Calories: %.2f kcal<br>"
                + "Protein: %.2f g<br>"
                + "Carbohydrates: %.2f g<br>"
                + "Fat: %.2f g</html>",
            nutrition.getCalories(),
            nutrition.getProtein(),
            nutrition.getCarbs(),
            nutrition.getFat()));
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Recipe Manager Error", JOptionPane.ERROR_MESSAGE);
  }
}
