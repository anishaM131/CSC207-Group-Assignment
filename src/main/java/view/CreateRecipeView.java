package view;

// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import entity.Recipe;
import entity.Ingredient;
import entity.NutritionInfo;
import interface_adapters.create_recipe.CreateRecipeController;
import interface_adapters.create_recipe.CreateRecipeState;
import interface_adapters.create_recipe.CreateRecipeViewModel;
import use_case.create_recipe.CreateRecipeInputData;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

/** The View for Create Recipe Use Case. */
public class CreateRecipeView extends JPanel implements PropertyChangeListener {

  // Conversion factors used to convert ingredient quantities into grams.
  private static final String[] UNITS = {"g", "kg", "oz", "lb"};
  private static final double[] GRAMS_PER_UNIT = {1.0, 1000.0, 28.3495, 453.592};

  private final String viewName = "create recipe";
  private final CreateRecipeViewModel viewModel;
  private CreateRecipeController controller;
  private String username = "";

  // Recipe details.
  private final JTextField nameField = new JTextField(25);
  private final JTextField servingSizeField = new JTextField("1", 5);
  private final JTextArea instructionsArea = new JTextArea(6, 40);

  // Ingredient search.
  private final JTextField searchField = new JTextField(25);
  private final JButton searchButton = new JButton("Search");
  private final DefaultListModel<String> resultsModel = new DefaultListModel<>();
  private final JList<String> resultsList = new JList<>(resultsModel);
  private final JButton selectButton = new JButton("Select food");
  private final JLabel selectedFoodLabel = new JLabel("No food selected");

  private final JTextField quantityField = new JTextField(6);
  private final JComboBox<String> unitBox = new JComboBox<>(UNITS);
  private final JButton addButton = new JButton("Add to recipe");

  // Ingredients added to the recipe.
  private final DefaultTableModel ingredientsModel =
      new DefaultTableModel(new String[] {"Ingredient", "Quantity (g)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };

  private final JTable ingredientsTable = new JTable(ingredientsModel);
  private final JButton removeButton = new JButton("Remove selected");

  // Nutrition and status.
  private final JLabel totalNutritionLabel = new JLabel("Total: -");
  private final JLabel perServingLabel = new JLabel("Per serving: -");
  private final JLabel errorLabel = new JLabel(" ");

  private final JButton previewButton = new JButton("Calculate Nutrition");
  private final JButton saveButton = new JButton("Save Recipe");

  /** Construct the View for the Create Recipe Use Case. */
  public CreateRecipeView(CreateRecipeViewModel viewModel) {
    this.viewModel = viewModel;

    viewModel.addPropertyChangeListener(this);

    buildLayout();
    addListeners();
  }

  private void buildLayout() {
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JPanel content = new JPanel();
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

    // Recipe details section.
    JPanel detailsPanel = new JPanel();
    detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
    detailsPanel.setBorder(BorderFactory.createTitledBorder("Recipe Details"));

    instructionsArea.setLineWrap(true);
    instructionsArea.setWrapStyleWord(true);

    detailsPanel.add(row(new JLabel("Recipe name:"), nameField));
    detailsPanel.add(row(new JLabel("Serving size:"), servingSizeField));
    detailsPanel.add(row(new JLabel("Preparation instructions:")));
    detailsPanel.add(new JScrollPane(instructionsArea));

    // Ingredient search section.
    JPanel searchPanel = new JPanel();
    searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
    searchPanel.setBorder(BorderFactory.createTitledBorder("Search Ingredients"));

    resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    searchPanel.add(row(searchField, searchButton));
    searchPanel.add(new JScrollPane(resultsList));
    searchPanel.add(row(selectButton));
    searchPanel.add(row(selectedFoodLabel));
    searchPanel.add(row(new JLabel("Quantity:"), quantityField, unitBox, addButton));

    // Ingredients table section.
    JPanel ingredientsPanel = new JPanel(new BorderLayout(5, 5));
    ingredientsPanel.setBorder(BorderFactory.createTitledBorder("Recipe Ingredients"));

    ingredientsPanel.add(new JScrollPane(ingredientsTable), BorderLayout.CENTER);
    ingredientsPanel.add(removeButton, BorderLayout.SOUTH);

    // Nutrition section.
    JPanel nutritionPanel = new JPanel();
    nutritionPanel.setLayout(new BoxLayout(nutritionPanel, BoxLayout.Y_AXIS));
    nutritionPanel.setBorder(BorderFactory.createTitledBorder("Nutrition Information"));

    nutritionPanel.add(totalNutritionLabel);
    nutritionPanel.add(perServingLabel);
    nutritionPanel.add(previewButton);

    errorLabel.setForeground(Color.RED);

    content.add(detailsPanel);
    content.add(Box.createVerticalStrut(10));
    content.add(searchPanel);
    content.add(Box.createVerticalStrut(10));
    content.add(ingredientsPanel);
    content.add(Box.createVerticalStrut(10));
    content.add(nutritionPanel);
    content.add(Box.createVerticalStrut(10));
    content.add(row(errorLabel));
    content.add(row(saveButton));

    add(new JScrollPane(content), BorderLayout.CENTER);
  }

  private JPanel row(Component... components) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    for (Component component : components) {
      panel.add(component);
    }

    return panel;
  }

  private void addListeners() {
    searchButton.addActionListener(e -> searchFoods());
    selectButton.addActionListener(e -> selectFood());
    addButton.addActionListener(e -> addIngredient());
    removeButton.addActionListener(e -> removeIngredient());
    previewButton.addActionListener(e -> previewNutrition());
    saveButton.addActionListener(e -> saveRecipe());
  }

  private void searchFoods() {
    if (controller == null) {
      showError("Create Recipe controller is not available.");
      return;
    }

    String query = searchField.getText().trim();

    if (query.isEmpty()) {
      showError("Please enter a food to search for.");
      return;
    }

    // Clear the previous search results and selection.
    CreateRecipeState state = viewModel.getState();
    state.setSearchResults(new ArrayList<>());
    state.setSelectedFood(null);
    state.setError(null);
    updateView();

    controller.searchFoods(query);
  }

  private void selectFood() {
    if (controller == null) {
      showError("Create Recipe controller is not available.");
      return;
    }

    int selectedIndex = resultsList.getSelectedIndex();

    if (selectedIndex < 0) {
      showError("Please select a food from the search results.");
      return;
    }

    List<Ingredient> results = viewModel.getState().getSearchResults();

    if (selectedIndex >= results.size()) {
      showError("Invalid food selection. Please search again.");
      return;
    }

    Ingredient selected = results.get(selectedIndex);
    controller.selectFood(selected.getFdcId());
  }

  private void addIngredient() {
    CreateRecipeState state = viewModel.getState();
    Ingredient ingredient = state.getSelectedFood();

    if (ingredient == null) {
      showError("Please select an ingredient first.");
      return;
    }

    try {
      double amount = Double.parseDouble(quantityField.getText().trim());

      if (!Double.isFinite(amount) || amount <= 0) {
        showError("Quantity must be a positive number.");
        return;
      }

      // Convert the entered quantity into grams.
      int unitIndex = unitBox.getSelectedIndex();
      double quantityInGrams = amount * GRAMS_PER_UNIT[unitIndex];

      if (!Double.isFinite(quantityInGrams)) {
        showError("The converted quantity is too large.");
        return;
      }

      List<Ingredient> ingredients = state.getSelectedIngredients();
      List<Double> quantities = state.getQuantities();

      // Combine quantities if the ingredient is already in the recipe.
      boolean alreadyAdded = false;

      for (int i = 0; i < ingredients.size(); i++) {
        if (ingredients.get(i).getFdcId().equals(ingredient.getFdcId())) {
          double updatedQuantity = quantities.get(i) + quantityInGrams;

          if (!Double.isFinite(updatedQuantity)) {
            showError("The combined quantity is too large.");
            return;
          }

          quantities.set(i, updatedQuantity);
          alreadyAdded = true;
          break;
        }
      }

      if (!alreadyAdded) {
        ingredients.add(ingredient);
        quantities.add(quantityInGrams);
      }

      // Update the state and clear the previous nutrition preview.
      state.setSelectedIngredients(ingredients);
      state.setQuantities(quantities);
      state.setTotalNutrition(null);
      state.setNutritionPerServing(null);
      state.setError(null);

      quantityField.setText("");
      updateView();

    } catch (NumberFormatException e) {
      showError("Please enter a valid quantity.");
    }
  }

  private void removeIngredient() {
    int selectedRow = ingredientsTable.getSelectedRow();

    if (selectedRow < 0) {
      showError("Please select an ingredient to remove.");
      return;
    }

    CreateRecipeState state = viewModel.getState();

    List<Ingredient> ingredients = state.getSelectedIngredients();
    List<Double> quantities = state.getQuantities();

    // Remove the ingredient and its corresponding quantity.
    ingredients.remove(selectedRow);
    quantities.remove(selectedRow);

    state.setSelectedIngredients(ingredients);
    state.setQuantities(quantities);

    // Clear the previous nutrition preview.
    state.setTotalNutrition(null);
    state.setNutritionPerServing(null);
    state.setError(null);

    updateView();
  }

  private void previewNutrition() {
    if (controller == null) {
      showError("Create Recipe controller is not available.");
      return;
    }

    CreateRecipeState state = viewModel.getState();

    try {
      int servingSize = Integer.parseInt(servingSizeField.getText().trim());

      if (servingSize <= 0) {
        showError("Serving size must be positive.");
        return;
      }

      List<Ingredient> ingredients = state.getSelectedIngredients();
      List<Double> quantities = state.getQuantities();

      if (ingredients.isEmpty()) {
        showError("Please add at least one ingredient.");
        return;
      }

      // Request a nutrition calculation without saving the recipe.
      controller.previewNutrition(ingredients, quantities, servingSize);

    } catch (NumberFormatException e) {
      showError("Please enter a valid serving size.");
    }
  }

  private void saveRecipe() {
    if (controller == null) {
      showError("Create Recipe controller is not available.");
      return;
    }

    try {
      String name = nameField.getText().trim();
      int servingSize = Integer.parseInt(servingSizeField.getText().trim());

      if (name.isEmpty()) {
        showError("Please enter a recipe name.");
        return;
      }

      if (servingSize <= 0) {
        showError("Serving size must be positive.");
        return;
      }

      CreateRecipeState state = viewModel.getState();

      List<Ingredient> ingredients = state.getSelectedIngredients();
      List<Double> quantities = state.getQuantities();

      if (ingredients.isEmpty()) {
        showError("Please add at least one ingredient.");
        return;
      }

      if (ingredients.size() != quantities.size()) {
        showError("Each ingredient must have a corresponding quantity.");
        return;
      }

      // Convert the instructions text into a list of individual steps.
      List<String> instructions = new ArrayList<>();

      for (String line : instructionsArea.getText().split("\\R")) {
        if (!line.isBlank()) {
          instructions.add(line.trim());
        }
      }

      CreateRecipeInputData inputData =
          new CreateRecipeInputData(
              username, name, servingSize, ingredients, quantities, instructions);

      controller.createRecipe(inputData);

    } catch (NumberFormatException e) {
      showError("Please enter a valid serving size.");
    }
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    // Update Swing components on the Event Dispatch Thread.
    SwingUtilities.invokeLater(() -> {
      updateView();

      CreateRecipeState state = viewModel.getState();
      Recipe recipe = state.getCreatedRecipe();

      if (recipe != null) {
        NutritionInfo total = state.getTotalNutrition();
        NutritionInfo perServing = state.getNutritionPerServing();

        String message =
            "Recipe \""
                + recipe.getName()
                + "\" was saved.\n\n"
                + "Total nutrition:\n"
                + formatNutrition(total)
                + "\n\n"
                + "Nutrition per serving:\n"
                + formatNutrition(perServing);

        JOptionPane.showMessageDialog(
            this, message, "Recipe Saved", JOptionPane.INFORMATION_MESSAGE);

        clearForm();
      }
    });
  }

  private void updateView() {
    CreateRecipeState state = viewModel.getState();

    String error = state.getError();
    errorLabel.setText(error == null ? " " : error);

    // Update the food search results, keeping the user's highlighted row.
    int highlighted = resultsList.getSelectedIndex();
    resultsModel.clear();

    for (Ingredient ingredient : state.getSearchResults()) {
      resultsModel.addElement(ingredient.getName());
    }

    if (highlighted >= 0 && highlighted < resultsModel.size()) {
      resultsList.setSelectedIndex(highlighted);
    }

    // Update the selected food information.
    Ingredient selectedFood = state.getSelectedFood();

    if (selectedFood == null) {
      selectedFoodLabel.setText("No food selected");
    } else {
      NutritionInfo nutrition = selectedFood.getNutritionPer100g();

      selectedFoodLabel.setText(
          selectedFood.getName() + " — " + formatNutrition(nutrition) + " per 100 g");
    }

    // Update the ingredients table.
    ingredientsModel.setRowCount(0);

    List<Ingredient> ingredients = state.getSelectedIngredients();
    List<Double> quantities = state.getQuantities();

    for (int i = 0; i < ingredients.size(); i++) {
      ingredientsModel.addRow(
          new Object[] {ingredients.get(i).getName(), String.format("%.2f", quantities.get(i))});
    }

    // Display the nutrition preview, if available.
    NutritionInfo total = state.getTotalNutrition();
    NutritionInfo perServing = state.getNutritionPerServing();

    totalNutritionLabel.setText(total == null ? "Total: -" : "Total: " + formatNutrition(total));

    perServingLabel.setText(
        perServing == null ? "Per serving: -" : "Per serving: " + formatNutrition(perServing));
  }

  private String formatNutrition(NutritionInfo nutrition) {
    if (nutrition == null) {
      return "Unavailable";
    }

    return String.format(
        "Calories: %.1f kcal | Protein: %.1f g | Carbs: %.1f g | Fat: %.1f g",
        nutrition.getCalories(), nutrition.getProtein(), nutrition.getCarbs(), nutrition.getFat());
  }

  private void clearForm() {
    CreateRecipeState state = viewModel.getState();

    nameField.setText("");
    servingSizeField.setText("1");
    instructionsArea.setText("");

    searchField.setText("");
    quantityField.setText("");
    resultsList.clearSelection();

    state.setSearchResults(new ArrayList<>());
    state.setSelectedIngredients(new ArrayList<>());
    state.setQuantities(new ArrayList<>());
    state.setSelectedFood(null);
    state.setTotalNutrition(null);
    state.setNutritionPerServing(null);

    state.setCreatedRecipe(null);
    state.setError(null);

    updateView();
  }

  private void showError(String message) {
    viewModel.getState().setError(message);
    updateView();
  }

  public String getViewName() {
    return viewName;
  }

  public void setCreateRecipeController(CreateRecipeController controller) {
    this.controller = controller;
  }

  public void setUsername(String username) {
    this.username = username;
  }
}
