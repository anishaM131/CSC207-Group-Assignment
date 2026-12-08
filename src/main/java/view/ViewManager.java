package view;

import interface_adapters.ViewManagerModel;
import interface_adapters.ViewManagerModelListener;
// CHECKSTYLE.OFF: ImportOrder
// CHECKSTYLE.OFF: AvoidStarImport
import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;

/** Manages navigation between the application's views. */
public class ViewManager extends JPanel implements ViewManagerModelListener {

  private static final String FOOD_TRACKER = "Food Tracker";
  private static final String GOALS_MONITOR = "Nutritional Goals Monitor";
  private static final String RECIPE_MANAGER = "Recipe Manager";
  private static final String CREATE_RECIPE = "Create Recipe";

  private final CardLayout cardLayout;
  private final JPanel cards;
  private final NutritionalGoalsMonitorView goalsMonitorView;

  /** Construct the view manager. */
  public ViewManager(
      ViewManagerModel viewManagerModel,
      FoodTrackerView foodTrackerView,
      NutritionalGoalsMonitorView goalsMonitorView,
      RecipeManagerView recipeManagerView,
      CreateRecipeView createRecipeView) {

    cardLayout = new CardLayout();
    cards = new JPanel(cardLayout);
    this.goalsMonitorView = goalsMonitorView;

    cards.add(foodTrackerView, FOOD_TRACKER);
    cards.add(goalsMonitorView, GOALS_MONITOR);
    cards.add(recipeManagerView, RECIPE_MANAGER);
    cards.add(createRecipeView, CREATE_RECIPE);

    JButton foodTrackerButton = new JButton(FOOD_TRACKER);
    JButton goalsButton = new JButton(GOALS_MONITOR);
    JButton recipeButton = new JButton(RECIPE_MANAGER);
    JButton createRecipeButton = new JButton(CREATE_RECIPE);

    foodTrackerButton.addActionListener(e -> viewManagerModel.setActiveView(FOOD_TRACKER));

    goalsButton.addActionListener(e -> viewManagerModel.setActiveView(GOALS_MONITOR));

    recipeButton.addActionListener(e -> viewManagerModel.setActiveView(RECIPE_MANAGER));

    createRecipeButton.addActionListener(e -> viewManagerModel.setActiveView(CREATE_RECIPE));

    JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

    navigationPanel.add(foodTrackerButton);
    navigationPanel.add(goalsButton);
    navigationPanel.add(recipeButton);
    navigationPanel.add(createRecipeButton);

    setLayout(new BorderLayout());
    add(navigationPanel, BorderLayout.NORTH);
    add(cards, BorderLayout.CENTER);

    viewManagerModel.addPropertyChangeListener(this);

    cardLayout.show(cards, viewManagerModel.getActiveView());
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    if ("activeView".equals(evt.getPropertyName())) {
      String activeView = (String) evt.getNewValue();

      cardLayout.show(cards, activeView);

      if (GOALS_MONITOR.equals(activeView)) {
        goalsMonitorView.refreshProgress();
      }
    }
  }
}
