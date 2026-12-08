package use_case.food_tracker;

import entity.MealEntry;
import java.time.LocalDate;
import java.util.List;

/** Data access interface for the Food Tracker use case. */
public interface FoodTrackerDataAccessInterface {

  /**
   * Saves a food entry for a user.
   *
   * @param username the user's username
   * @param entry the food entry to save
   */
  void addFoodEntry(String username, MealEntry entry);

  /**
   * Retrieves all food entries for a user on a specific date.
   *
   * @param username the user's username
   * @param date the date to retrieve
   * @return the user's food entries for that date
   */
  List<MealEntry> getFoodEntries(String username, LocalDate date);
}
