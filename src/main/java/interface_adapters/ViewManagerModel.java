package interface_adapters;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Stores the currently active application view. */
public class ViewManagerModel {

  private String activeView = "Food Tracker";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  public String getActiveView() {
    return activeView;
  }

  /** Set the active view for view manager model. */
  public void setActiveView(String activeView) {
    String previousView = this.activeView;
    this.activeView = activeView;

    support.firePropertyChange("activeView", previousView, activeView);
  }

  /** Listener for changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
