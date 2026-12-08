package use_case.nutritional_goals_monitor;

import entity.NutritionGoals;
import org.junit.jupiter.api.Test;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import static org.junit.jupiter.api.Assertions.*;

/** Test for Goals Monitor Use Case. */
class NutritionalGoalsInteractorTest {

  @Test
  void successSaveGoalsAndCalculateRemainingTest() {
    InMemoryGoalsDataAccessObject dao = new InMemoryGoalsDataAccessObject();

    NutritionalGoalsMonitorOutputBoundary presenter =
        new NutritionalGoalsMonitorOutputBoundary() {
          @Override
          public void prepareSuccessView(NutritionalGoalsMonitorOutputData outputData) {
            assertEquals(2200, outputData.getGoals().getTargetCalories(), 0.01);
            assertEquals(1050, outputData.getRemaining().getCalories(), 0.01);
            assertEquals(75, outputData.getRemaining().getProtein(), 0.01);
            assertEquals(100, outputData.getRemaining().getCarbs(), 0.01);
            assertEquals(38, outputData.getRemaining().getFat(), 0.01);
          }

          @Override
          public void prepareFailView(String errorMessage) {
            fail("Unexpected failure: " + errorMessage);
          }
        };

    NutritionalGoalsMonitorInputBoundary interactor =
        new NutritionalGoalsMonitorInteractor(dao, presenter);
    interactor.execute(new NutritionalGoalsMonitorInputData("anisha", 2200, 160, 220, 70));
  }

  @Test
  void failureNegativeTargetTest() {
    InMemoryGoalsDataAccessObject dao = new InMemoryGoalsDataAccessObject();

    NutritionalGoalsMonitorOutputBoundary presenter =
        new NutritionalGoalsMonitorOutputBoundary() {
          @Override
          public void prepareSuccessView(NutritionalGoalsMonitorOutputData outputData) {
            fail("Expected prepareFailView for negative calorie goal.");
          }

          @Override
          public void prepareFailView(String errorMessage) {
            assertEquals("Nutritional goals cannot be negative.", errorMessage);
          }
        };

    NutritionalGoalsMonitorInputBoundary interactor =
        new NutritionalGoalsMonitorInteractor(dao, presenter);
    interactor.execute(new NutritionalGoalsMonitorInputData("anisha", -500, 150, 200, 65));
  }

  @Test
  void successLoadProgressTest() {
    InMemoryGoalsDataAccessObject dao = new InMemoryGoalsDataAccessObject();
    dao.saveGoals("default", new NutritionGoals(2000, 150, 200, 65));

    NutritionalGoalsMonitorOutputBoundary presenter =
        new NutritionalGoalsMonitorOutputBoundary() {
          @Override
          public void prepareSuccessView(NutritionalGoalsMonitorOutputData outputData) {
            assertEquals(850, outputData.getRemaining().getCalories(), 0.01);
            assertEquals(65, outputData.getRemaining().getProtein(), 0.01);
          }

          @Override
          public void prepareFailView(String errorMessage) {
            fail("Unexpected failure: " + errorMessage);
          }
        };

    NutritionalGoalsMonitorInputBoundary interactor =
        new NutritionalGoalsMonitorInteractor(dao, presenter);
    interactor.loadProgress("anisha");
  }

  @Test
  void highProteinStrategyWarningTest() {
    InMemoryGoalsDataAccessObject dao = new InMemoryGoalsDataAccessObject();

    NutritionalGoalsMonitorOutputBoundary presenter =
        new NutritionalGoalsMonitorOutputBoundary() {
          @Override
          public void prepareSuccessView(NutritionalGoalsMonitorOutputData outputData) {
            assertEquals(
                "Warning: High-protein mode recommends at least 1,500 kcal.",
                outputData.getWarningMessage());
          }

          @Override
          public void prepareFailView(String errorMessage) {
            fail("Unexpected failure: " + errorMessage);
          }
        };

    NutritionalGoalsMonitorInputBoundary interactor =
        new NutritionalGoalsMonitorInteractor(dao, presenter);
    interactor.execute(
        new NutritionalGoalsMonitorInputData(
            "anisha", 1300, 80, 120, 40, new HighProteinWarningStrategy()));
  }
}
