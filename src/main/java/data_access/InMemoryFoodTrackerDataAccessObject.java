package data_access;

import entity.MealEntry;
import use_case.food_tracker.FoodTrackerDataAccessInterface;
// CHECKSTYLE.OFF: AvoidStarImport
// CHECKSTYLE.OFF: ImportOrder
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** In-memory data access object for the Food Tracker use case. */
public class InMemoryFoodTrackerDataAccessObject implements FoodTrackerDataAccessInterface {

  private final Map<String, List<MealEntry>> foodEntries = new HashMap<>();

  @Override
  public void addFoodEntry(String username, MealEntry entry) {
    foodEntries.putIfAbsent(username, new ArrayList<>());
    foodEntries.get(username).add(entry);
  }

  @Override
  public List<MealEntry> getFoodEntries(String username, LocalDate date) {
    List<MealEntry> dailyEntries = new ArrayList<>();

    for (MealEntry entry : foodEntries.getOrDefault(username, new ArrayList<>())) {
      if (entry.getDate().equals(date)) {
        dailyEntries.add(entry);
      }
    }

    return dailyEntries;
  }
}
