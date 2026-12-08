package view;

import entity.MealType;
import entity.NutritionInfo;
import interface_adapters.food_tracker.FoodTrackerController;
import interface_adapters.food_tracker.FoodTrackerState;
import interface_adapters.food_tracker.FoodTrackerViewModel;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/** The View for Food Tracker Use Case. */
public class FoodTrackerView extends JPanel implements PropertyChangeListener {

  private final FoodTrackerViewModel viewModel;
  private FoodTrackerController controller;

  private final JTextField foodNameField = new JTextField(12);
  private final JTextField quantityField = new JTextField(8);
  private final JTextField unitField = new JTextField(8);

  private final JTextField caloriesField = new JTextField(8);
  private final JTextField proteinField = new JTextField(8);
  private final JTextField carbsField = new JTextField(8);
  private final JTextField fatField = new JTextField(8);

  private final JComboBox<MealType> mealTypeBox = new JComboBox<>(MealType.values());

  private final DefaultListModel<String> entryListModel = new DefaultListModel<>();

  private final JList<String> entryList = new JList<>(entryListModel);

  private final JLabel caloriesSummary = new JLabel("Calories: 0 kcal");

  private final JLabel proteinSummary = new JLabel("Protein: 0 g");

  private final JLabel carbsSummary = new JLabel("Carbs: 0 g");

  private final JLabel fatSummary = new JLabel("Fat: 0 g");

  private final JLabel errorLabel = new JLabel("");

  /** Construct the View for Create Recipe Use Case. */
  public FoodTrackerView(FoodTrackerViewModel viewModel) {

    this.viewModel = viewModel;
    this.viewModel.addPropertyChangeListener(this);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    errorLabel.setForeground(Color.RED);

    // Food input panel
    JPanel inputPanel = new JPanel(new GridLayout(8, 2, 8, 8));

    inputPanel.setBorder(BorderFactory.createTitledBorder("Log Food"));

    inputPanel.add(new JLabel("Food Name:"));
    inputPanel.add(foodNameField);

    inputPanel.add(new JLabel("Meal Type:"));
    inputPanel.add(mealTypeBox);

    inputPanel.add(new JLabel("Quantity:"));
    inputPanel.add(quantityField);

    inputPanel.add(new JLabel("Unit:"));
    inputPanel.add(unitField);

    inputPanel.add(new JLabel("Calories per unit:"));
    inputPanel.add(caloriesField);

    inputPanel.add(new JLabel("Protein per unit (g):"));
    inputPanel.add(proteinField);

    inputPanel.add(new JLabel("Carbs per unit (g):"));
    inputPanel.add(carbsField);

    inputPanel.add(new JLabel("Fat per unit (g):"));
    inputPanel.add(fatField);

    JButton addButton = new JButton("Add Food");

    addButton.addActionListener(e -> addFood());

    // Daily nutrition panel
    JPanel summaryPanel = new JPanel(new GridLayout(4, 1, 6, 6));

    summaryPanel.setBorder(BorderFactory.createTitledBorder("Today's Nutrition"));

    summaryPanel.add(caloriesSummary);
    summaryPanel.add(proteinSummary);
    summaryPanel.add(carbsSummary);
    summaryPanel.add(fatSummary);

    // Food entries panel
    JPanel entriesPanel = new JPanel(new BorderLayout());

    entriesPanel.setBorder(BorderFactory.createTitledBorder("Food Log"));

    entriesPanel.add(new JScrollPane(entryList), BorderLayout.CENTER);

    add(inputPanel);
    add(addButton);
    add(errorLabel);
    add(summaryPanel);
    add(entriesPanel);
  }

  private void addFood() {

    if (controller == null) {
      errorLabel.setText("Food Tracker is not connected.");
      return;
    }

    try {
      String foodName = foodNameField.getText();

      MealType mealType = (MealType) mealTypeBox.getSelectedItem();

      double quantity = Double.parseDouble(quantityField.getText());

      String unit = unitField.getText();

      NutritionInfo nutrition =
          new NutritionInfo(
              Double.parseDouble(caloriesField.getText()),
              Double.parseDouble(proteinField.getText()),
              Double.parseDouble(carbsField.getText()),
              Double.parseDouble(fatField.getText()));

      controller.execute(
          viewModel.getState().getUsername(),
          foodName,
          mealType,
          quantity,
          unit,
          nutrition,
          viewModel.getState().getSelectedDate());

    } catch (NumberFormatException ex) {
      errorLabel.setText("Please enter valid numbers for quantity and nutrition.");
    }
  }

  /** Set Controller for Food Tracker View. */
  public void setController(FoodTrackerController controller) {
    this.controller = controller;

    this.controller.loadDailyLog(
        viewModel.getState().getUsername(), viewModel.getState().getSelectedDate());
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {

    FoodTrackerState state = (FoodTrackerState) evt.getNewValue();

    if (state.getErrorMessage() != null) {
      errorLabel.setText(state.getErrorMessage());
      return;
    }

    errorLabel.setText("");

    entryListModel.clear();

    for (entity.MealEntry entry : state.getEntries()) {
      entryListModel.addElement(
          entry.getMealType()
              + " - "
              + entry.getFoodName()
              + " - "
              + entry.getQuantity()
              + " "
              + entry.getUnit());
    }

    caloriesSummary.setText(String.format("Calories: %.1f kcal", state.getConsumedCalories()));

    proteinSummary.setText(String.format("Protein: %.1f g", state.getConsumedProtein()));

    carbsSummary.setText(String.format("Carbs: %.1f g", state.getConsumedCarbs()));

    fatSummary.setText(String.format("Fat: %.1f g", state.getConsumedFat()));
  }
}
