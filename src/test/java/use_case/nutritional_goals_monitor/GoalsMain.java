package use_case.nutritional_goals_monitor;

import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorController;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorPresenter;
import interface_adapters.nutritional_goals_monitor.NutritionalGoalsMonitorViewModel;
import view.NutritionalGoalsMonitorView;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import javax.swing.*;

/**
 * This is a tester of the UI for Nutritional Goals Monitor,
 * For team members to see
 */
public class GoalsMain {
  /** Test Main. */
  public static void main(String[] args) {
    JFrame frame = new JFrame("Nutritional Goals Tracker");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setSize(450, 400);

    NutritionalGoalsMonitorViewModel viewModel = new NutritionalGoalsMonitorViewModel();
    NutritionalGoalsMonitorView view = new NutritionalGoalsMonitorView(viewModel);

    InMemoryGoalsDataAccessObject dao = new InMemoryGoalsDataAccessObject(
    );
    NutritionalGoalsMonitorPresenter presenter = new NutritionalGoalsMonitorPresenter(viewModel);
    NutritionalGoalsMonitorInputBoundary interactor =
        new NutritionalGoalsMonitorInteractor(dao, presenter);
    NutritionalGoalsMonitorController controller =
        new NutritionalGoalsMonitorController(interactor);

    view.setController(controller);

    frame.add(view);
    frame.setVisible(true);
  }
}
