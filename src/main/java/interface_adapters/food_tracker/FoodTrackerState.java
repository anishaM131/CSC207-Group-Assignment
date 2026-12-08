package interface_adapters.food_tracker;

import entity.MealEntry;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Stores the state of the Food Tracker view. */
public class FoodTrackerState {

  private String username = "default_user";
  private LocalDate selectedDate = LocalDate.now(ZoneId.systemDefault());

  private List<MealEntry> entries = new ArrayList<>();

  private double consumedCalories;
  private double consumedProtein;
  private double consumedCarbs;
  private double consumedFat;

  private String errorMessage;

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public LocalDate getSelectedDate() {
    return selectedDate;
  }

  public void setSelectedDate(LocalDate selectedDate) {
    this.selectedDate = selectedDate;
  }

  public List<MealEntry> getEntries() {
    return entries;
  }

  public void setEntries(List<MealEntry> entries) {
    this.entries = entries;
  }

  public double getConsumedCalories() {
    return consumedCalories;
  }

  public void setConsumedCalories(double consumedCalories) {
    this.consumedCalories = consumedCalories;
  }

  public double getConsumedProtein() {
    return consumedProtein;
  }

  public void setConsumedProtein(double consumedProtein) {
    this.consumedProtein = consumedProtein;
  }

  public double getConsumedCarbs() {
    return consumedCarbs;
  }

  public void setConsumedCarbs(double consumedCarbs) {
    this.consumedCarbs = consumedCarbs;
  }

  public double getConsumedFat() {
    return consumedFat;
  }

  public void setConsumedFat(double consumedFat) {
    this.consumedFat = consumedFat;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}
