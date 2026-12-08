package edu.bu.met.cs665.archive;

import edu.bu.met.cs665.model.MediaCategory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Course: CS-665 Software Designs and Patterns
 * Date: 12/05/2026
 * Name: Tiansheng Fu
 * Description: Composite class representing a shelf, crate, or box set that groups
 * ArchiveComponent objects and supports nested sub-collections.
 */

public final class MediaCollection implements ArchiveComponent {

  private static final String INDENT_STEP = "  ";

  private final String name;
  private final List<ArchiveComponent> components = new ArrayList<>();

  /** Creates a new empty MediaCollection with a validated name. */
  public MediaCollection(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Collection name must not be null or blank.");
    }
    this.name = name.trim();
  }

  /** Adds a media item or sub-collection while blocking nulls, duplicates, and cycles. */
  public void add(ArchiveComponent component) {
    if (component == null) {
      throw new IllegalArgumentException("Component must not be null.");
    }
    if (createsCycle(component)) {
      throw new IllegalArgumentException("Cannot add a collection to itself or create a cycle.");
    }
    if (!components.contains(component)) {
      components.add(component);
    }
  }

  /** Removes a media item or sub-collection from this collection. */
  public void remove(ArchiveComponent component) {
    components.remove(component);
  }

  /** Returns an unmodifiable view of the direct child components. */
  public List<ArchiveComponent> getComponents() {
    return Collections.unmodifiableList(components);
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public int getItemCount() {
    return components.stream().mapToInt(ArchiveComponent::getItemCount).sum();
  }

  @Override
  public double getTotalValue() {
    return components.stream().mapToDouble(ArchiveComponent::getTotalValue).sum();
  }

  @Override
  public String display(String indent) {
    String prefix = indent == null ? "" : indent;
    StringBuilder builder = new StringBuilder();
    builder.append(String.format(Locale.US, "%s+ %s (%d items, $%.2f)",
        prefix, name, getItemCount(), getTotalValue()));
    for (ArchiveComponent component : components) {
      builder.append(System.lineSeparator()).append(component.display(prefix + INDENT_STEP));
    }
    return builder.toString();
  }

  @Override
  public List<MediaItem> findByCategory(MediaCategory category) {
    if (category == null) {
      throw new IllegalArgumentException("Category must not be null.");
    }
    // Delegate polymorphically to every child without instanceof checks.
    List<MediaItem> matches = new ArrayList<>();
    for (ArchiveComponent component : components) {
      matches.addAll(component.findByCategory(category));
    }
    return Collections.unmodifiableList(matches);
  }

  // Checks recursively whether adding the candidate would form a cycle back to this collection.
  private boolean createsCycle(ArchiveComponent candidate) {
    if (candidate == this) {
      return true;
    }
    if (candidate instanceof MediaCollection) {
      MediaCollection sub = (MediaCollection) candidate;
      return sub.components.stream().anyMatch(this::createsCycle);
    }
    return false;
  }
}