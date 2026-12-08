package view;

import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorController;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorState;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorViewModel;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/** The View for the Goals Monitor Use Case. */
public class NutritionalGoalsMonitorView extends JPanel implements PropertyChangeListener {

  // These fields are required for the view to communicate with the application.
  // The Swing view is not intended to be serialized.
  @SuppressWarnings("java:S1948")
  private final NutritionalGoalsMonitorViewModel viewModel;

  @SuppressWarnings("java:S1948")
  private NutritionalGoalsMonitorController controller;

  private final JTextField caloriesField = new JTextField(8);
  private final JTextField proteinField = new JTextField(8);
  private final JTextField carbsField = new JTextField(8);
  private final JTextField fatField = new JTextField(8);

  private final JComboBox<String> modeSelector =
      new JComboBox<>(
          new String[] {
            "Standard Health", "High-Protein", "Low-Carb / Keto", "High-Protein + Keto"
          });

  private final JLabel caloriesSummary = new JLabel("Calories: 0 / 0 kcal (Remaining: 0)");
  private final JLabel proteinSummary = new JLabel("Protein: 0 / 0 g (Remaining: 0)");
  private final JLabel carbsSummary = new JLabel("Carbs: 0 / 0 g (Remaining: 0)");
  private final JLabel fatSummary = new JLabel("Fat: 0 / 0 g (Remaining: 0)");
  private final JLabel errorLabel = new JLabel("");

  /** Construct the view for the Goals Monitor Use Case. */
  public NutritionalGoalsMonitorView(NutritionalGoalsMonitorViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addPropertyChangeListener(this);

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    errorLabel.setForeground(Color.RED);

    // Input Panel
    JPanel inputPanel = new JPanel(new GridLayout(5, 2, 8, 8));
    inputPanel.setBorder(BorderFactory.createTitledBorder("Set Daily Targets"));

    inputPanel.add(new JLabel("Target Calories (kcal):"));
    inputPanel.add(caloriesField);

    inputPanel.add(new JLabel("Target Protein (g):"));
    inputPanel.add(proteinField);

    inputPanel.add(new JLabel("Target Carbs (g):"));
    inputPanel.add(carbsField);

    inputPanel.add(new JLabel("Target Fat (g):"));
    inputPanel.add(fatField);

    inputPanel.add(new JLabel("Goal Mode:"));
    inputPanel.add(modeSelector);

    JButton saveButton = new JButton("Save Goals");
    saveButton.addActionListener(e -> {
      if (controller != null) {
        controller.execute(
            viewModel.getState().getUsername(),
            caloriesField.getText(),
            proteinField.getText(),
            carbsField.getText(),
            fatField.getText(),
            (String) modeSelector.getSelectedItem());
      }
    });

    // Progress Panel
    JPanel progressPanel = new JPanel(new GridLayout(4, 1, 6, 6));
    progressPanel.setBorder(BorderFactory.createTitledBorder("Today's Progress"));

    progressPanel.add(caloriesSummary);
    progressPanel.add(proteinSummary);
    progressPanel.add(carbsSummary);
    progressPanel.add(fatSummary);

    add(inputPanel);
    add(saveButton);
    add(errorLabel);
    add(progressPanel);
  }

  /** Set the Controller for the Goals Monitor Use Case. */
  public void setController(NutritionalGoalsMonitorController controller) {
    this.controller = controller;
    refreshProgress();
  }

  /** Refresh progress for the goals monitor use case. */
  public void refreshProgress() {
    if (controller != null) {
      controller.loadProgress(viewModel.getState().getUsername());
    }
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    NutritionalGoalsMonitorState state = viewModel.getState();

    if (state.getErrorMessage() != null) {
      errorLabel.setForeground(Color.RED);
      errorLabel.setText(state.getErrorMessage());
      return;
    }

    if (state.getWarningMessage() != null) {
      errorLabel.setForeground(Color.ORANGE);
      errorLabel.setText(state.getWarningMessage());
    } else {
      errorLabel.setText("");
    }

    // Populate input boxes with current saved goals
    caloriesField.setText(String.valueOf(state.getTargetCalories()));
    proteinField.setText(String.valueOf(state.getTargetProtein()));
    carbsField.setText(String.valueOf(state.getTargetCarbs()));
    fatField.setText(String.valueOf(state.getTargetFat()));

    // Update progress labels
    caloriesSummary.setText(
        formatLine(
            "Calories",
            "kcal",
            state.getConsumedCalories(),
            state.getTargetCalories(),
            state.getRemainingCalories()));

    proteinSummary.setText(
        formatLine(
            "Protein",
            "g",
            state.getConsumedProtein(),
            state.getTargetProtein(),
            state.getRemainingProtein()));

    carbsSummary.setText(
        formatLine(
            "Carbs",
            "g",
            state.getConsumedCarbs(),
            state.getTargetCarbs(),
            state.getRemainingCarbs()));

    fatSummary.setText(
        formatLine(
            "Fat", "g", state.getConsumedFat(), state.getTargetFat(), state.getRemainingFat()));
  }

  private String formatLine(
      String label, String unit, double consumed, double target, double remaining) {
    return String.format(
        "%s: %.1f / %.1f %s (Remaining: %.1f %s)", label, consumed, target, unit, remaining, unit);
  }
}
