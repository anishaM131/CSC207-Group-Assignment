package use_case.food_tracker;

/** Output boundary for the Food Tracker use case. */
public interface FoodTrackerOutputBoundary {

  /** Prepare a success view for food tracker use case. */
  void prepareSuccessView(FoodTrackerOutputData outputData);

  /** Prepare a fail view for food tracker use case. */
  void prepareFailView(String errorMessage);
}
